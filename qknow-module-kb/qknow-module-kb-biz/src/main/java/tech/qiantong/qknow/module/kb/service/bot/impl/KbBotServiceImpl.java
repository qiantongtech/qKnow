/*
 * This file is part of qKnow.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qKnow logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
 */

package tech.qiantong.qknow.module.kb.service.bot.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qknow.common.exception.ServiceException;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotSaveReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.flow.vo.KbFlowVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.agent.KbAgentConfigDO;
import tech.qiantong.qknow.module.kb.dal.dataobject.bot.KbBotApikeyDO;
import tech.qiantong.qknow.module.kb.dal.dataobject.bot.KbBotDO;
import tech.qiantong.qknow.module.kb.dal.dataobject.flow.KbFlowNodeDO;
import tech.qiantong.qknow.module.kb.dal.enums.BotTypeEnums;
import tech.qiantong.qknow.module.kb.dal.mapper.agent.KbAgentConfigMapper;
import tech.qiantong.qknow.module.kb.dal.mapper.bot.KbBotApikeyMapper;
import tech.qiantong.qknow.module.kb.dal.mapper.bot.KbBotMapper;
import tech.qiantong.qknow.module.kb.dal.mapper.flow.KbFlowNodeMapper;
import tech.qiantong.qknow.module.kb.service.bot.IKbBotService;
import tech.qiantong.qknow.module.kb.service.flow.IKbFlowEdgeService;
import tech.qiantong.qknow.module.kb.service.flow.IKbFlowNodeService;
import tech.qiantong.qknow.module.kb.service.flow.IKbFlowService;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * bot 管理Service业务层处理
 *
 * @author qknow
 * @date 2026-03-18
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class KbBotServiceImpl extends ServiceImpl<KbBotMapper, KbBotDO> implements IKbBotService {

    @Resource
    private IKbFlowService flowService;

    @Resource
    private IKbFlowNodeService flowNodeService;
    @Resource
    private IKbFlowEdgeService flowEdgeService;
    @Resource
    private KbFlowNodeMapper flowNodeMapper;
    @Resource
    private KbBotApikeyMapper botApikeyMapper;
    @Resource
    private KbAgentConfigMapper agentConfigMapper;

    /**
     * 获得bot 管理分页列表
     *
     * @param pageReqVO 分页请求
     * @return bot 管理分页列表
     */
    @Override
    public PageResult<KbBotDO> getKbBotPage(KbBotPageReqVO pageReqVO) {
        PageResult<KbBotDO> page = baseMapper.selectPage(pageReqVO);
        fillBotCounts(page.getList());
        return page;
    }

    /**
     * 创建bot 管理
     *
     * @param createReqVO bot 管理信息
     * @return bot 管理编号
     */
    @Override
    public Long createKbBot(KbBotSaveReqVO createReqVO) {
        KbBotDO dictType = BeanUtils.toBean(createReqVO, KbBotDO.class);
        baseMapper.insert(dictType);
        return dictType.getId();
    }

    /**
     * 更新bot 管理
     *
     * @param updateReqVO bot 管理信息
     */
    @Override
    public int updateKbBot(KbBotSaveReqVO updateReqVO) {
        // 相关校验

        // 更新bot 管理
        KbBotDO updateObj = BeanUtils.toBean(updateReqVO, KbBotDO.class);
        return baseMapper.updateById(updateObj);
    }

    /**
     * 删除bot
     *
     * @param idList botId 集合
     */
    @Override
    public int removeKbBot(Collection<Long> idList) {
        int result = 0;
        // 批量删除bot 管理
        for (Long id : idList) {
            result += removeKbBot(id);
        }
        return result;
    }

    /**
     * 获得 bot
     *
     * @param id botId
     * @return bot
     */
    @Override
    public KbBotDO getKbBotById(Long id) {
        KbBotDO bot = baseMapper.selectById(id);
        if (bot != null) {
            fillBotCounts(List.of(bot));
        }
        return bot;
    }

    private void fillBotCounts(List<KbBotDO> bots) {
        if (bots.isEmpty()) {
            return;
        }

        List<Long> botIds = bots.stream().map(KbBotDO::getId).toList();
        Map<Long, Integer> keyCounts = mapBotCounts(botApikeyMapper.selectMaps(new QueryWrapper<KbBotApikeyDO>()
                .select("bot_id", "COUNT(*) AS record_count")
                .in("bot_id", botIds)
                .groupBy("bot_id")));

        List<Long> flowIds = bots.stream()
                .filter(bot -> isFlow(bot.getType()))
                .map(KbBotDO::getId)
                .toList();
        Map<Long, Integer> nodeCounts = flowIds.isEmpty() ? Map.of()
                : mapBotCounts(flowNodeMapper.selectMaps(new QueryWrapper<KbFlowNodeDO>()
                        .select("bot_id", "COUNT(*) AS record_count")
                        .in("bot_id", flowIds)
                        .groupBy("bot_id")));

        List<Long> agentIds = bots.stream()
                .filter(bot -> BotTypeEnums.get(bot.getType()) == BotTypeEnums.AGENT)
                .map(KbBotDO::getId)
                .toList();
        Map<Long, Integer> toolCounts = agentIds.isEmpty() ? Map.of()
                : agentConfigMapper.selectList(new QueryWrapper<KbAgentConfigDO>()
                        .select("bot_id", "tool_method_ids")
                        .in("bot_id", agentIds))
                .stream()
                .collect(Collectors.toMap(KbAgentConfigDO::getBotId,
                        config -> countToolMethods(config.getToolMethodIds()), Integer::max));

        for (KbBotDO bot : bots) {
            bot.setApiKeyNum(keyCounts.getOrDefault(bot.getId(), 0));
            Map<Long, Integer> counts = BotTypeEnums.get(bot.getType()) == BotTypeEnums.AGENT
                    ? toolCounts : nodeCounts;
            bot.setNodeNum(counts.getOrDefault(bot.getId(), 0));
        }
    }

    private boolean isFlow(Integer type) {
        BotTypeEnums botType = BotTypeEnums.get(type);
        return botType == BotTypeEnums.WORK_FLOW || botType == BotTypeEnums.CHAT_FLOW;
    }

    private Map<Long, Integer> mapBotCounts(List<Map<String, Object>> rows) {
        return rows.stream().collect(Collectors.toMap(
                row -> ((Number) row.get("bot_id")).longValue(),
                row -> ((Number) row.get("record_count")).intValue()));
    }

    private int countToolMethods(String toolMethodIds) {
        if (toolMethodIds == null) {
            return 0;
        }
        return (int) Arrays.stream(toolMethodIds.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .distinct()
                .count();
    }

    /**
     * 删除 bot
     *
     * @param id botId
     */
    private int removeKbBot(Long id) {
        // 首先根据id 获取 bot
        KbBotDO kbBotDO = baseMapper.selectById(id);
        if (kbBotDO.getBuiltinFlag().equals(1)){
            throw new ServiceException("内置 Bot，不允许删除");
        }
        // 如果是 chatFlow 或者 workflow 需要进一步删除流程数据
        if (Objects.equals(kbBotDO.getType(), BotTypeEnums.WORK_FLOW.getCode())
                || Objects.equals(kbBotDO.getType(), BotTypeEnums.CHAT_FLOW.getCode())) {
            flowService.deleteByBotId(kbBotDO.getId());
        }
        return baseMapper.deleteById(id);
    }

    /**
     * 复制bot 管理
     *
     * @param createReqVO bot 管理信息
     * @return bot 管理编号
     */
    @Override
    public Long copyKbBot(KbBotSaveReqVO createReqVO) {
        // 1. 获取【源Bot ID】
        Long sourceBotId = createReqVO.getId();

        // 2. 构建新Bot
        KbBotDO newBot = BeanUtils.toBean(createReqVO, KbBotDO.class);
        newBot.setId(null); // 关键：新Bot必须清空ID，让数据库自增
        newBot.setBuiltinFlag(0);
        baseMapper.insert(newBot);
        Long newBotId = newBot.getId(); // 拿到新生成的ID

        // 3. 查询【源Bot】的流程节点、连线
        KbFlowVO flowVO = new KbFlowVO();
        flowVO.setNodes(flowNodeService.flowVOByBotId(sourceBotId));
        flowVO.setEdges(flowEdgeService.flowVOByBotId(sourceBotId));

        // 4. 把流程绑定到【新Bot】
        flowVO.setBotId(newBotId);
        flowVO.setWorkspaceId(newBot.getWorkspaceId());
        // 5. 批量保存新流程
        flowNodeService.submitBatch(flowVO);
        flowEdgeService.submitBatch(flowVO);

        return newBotId;
    }


}
