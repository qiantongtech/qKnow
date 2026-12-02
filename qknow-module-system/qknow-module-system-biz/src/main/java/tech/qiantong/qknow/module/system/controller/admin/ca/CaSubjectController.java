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

package tech.qiantong.qknow.module.system.controller.admin.ca;

import tech.qiantong.qknow.common.annotation.Log;
import tech.qiantong.qknow.common.core.controller.BaseController;
import tech.qiantong.qknow.common.core.domain.AjaxResult;
import tech.qiantong.qknow.common.utils.poi.ExcelUtil;
import tech.qiantong.qknow.module.system.ca.domain.CaSubject;
import tech.qiantong.qknow.module.system.ca.service.ICaSubjectService;
import tech.qiantong.qknow.common.constant.Constants;
import tech.qiantong.qknow.common.core.page.TableDataInfo;
import tech.qiantong.qknow.common.enums.BusinessType;
import tech.qiantong.qknow.common.utils.StringUtils;
import tech.qiantong.qknow.common.utils.ca.CaGenerateRootCertificate;
import tech.qiantong.qknow.config.ServerConfig;
import tech.qiantong.qknow.file.util.FileUploadUtil;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 主体管理Controller
 *
 * @author qknow
 * @date 2024-08-18
 */
@RestController
@RequestMapping("/ca/subject")
public class CaSubjectController extends BaseController
{
    @Autowired
    private ICaSubjectService caSubjectService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ServerConfig serverConfig;

    @Value("${dromara.x-file-storage.local-plus[0].storage-path}")
    private String storagePath;

    @PostConstruct
    public void init() {
        FileUploadUtil.init(fileStorageService, serverConfig, storagePath);
    }
    /**
     * 查询主体管理列表
     */
    @PreAuthorize("@ss.hasPermi('ca:subject:list')")
    @GetMapping("/list")
    public TableDataInfo list(CaSubject caSubject)
    {
        startPage();
        List<CaSubject> list = caSubjectService.selectCaSubjectList(caSubject);
        return getDataTable(list);
    }

    /**
     * 导出主体管理列表
     */
    @PreAuthorize("@ss.hasPermi('ca:subject:export')")
    @Log(title = "主体管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CaSubject caSubject)
    {
        List<CaSubject> list = caSubjectService.selectCaSubjectList(caSubject);
        ExcelUtil<CaSubject> util = new ExcelUtil<CaSubject>(CaSubject.class);
        util.exportExcel(response, list, "主体管理数据");
    }

    /**
     * 获取主体管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('ca:subject:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(caSubjectService.selectCaSubjectById(id));
    }

    /**
     * 新增主体管理
     */
    @PreAuthorize("@ss.hasPermi('ca:subject:add')")
    @Log(title = "主体管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CaSubject caSubject)
    {
        // 构建证书的 DN 名称
        String dnNameStr = StringUtils.format("CN={}, OU={}, O={}, L={}, ST={}, C={}",
                caSubject.getCn(), caSubject.getOu(),
                caSubject.getO(), caSubject.getL(),
                caSubject.getSt(), caSubject.getC());

        // 生成并获取根证书和私钥的文件列表
        List<MultipartFile> fileList = CaGenerateRootCertificate.generateRootCertificate(dnNameStr);

        // 上传并获取证书和私钥的文件信息
        FileInfo cert = FileUploadUtil.upload(fileList.get(0), "ca/");
        FileInfo privateKey = FileUploadUtil.upload(fileList.get(1), "ca/");

        // 更新数据信息
        caSubject.setCertificate(Constants.RESOURCE_PREFIX + "/" + cert.getPath() + cert.getFilename());
        caSubject.setPrivateKey(Constants.RESOURCE_PREFIX + "/" + privateKey.getPath() + privateKey.getFilename());
        caSubject.setCreatorId(getUserId());
        caSubject.setCreateBy(getNickName());
        return toAjax(caSubjectService.insertCaSubject(caSubject));
    }

    /**
     * 修改主体管理
     */
    @PreAuthorize("@ss.hasPermi('ca:subject:edit')")
    @Log(title = "主体管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CaSubject caSubject)
    {
        return toAjax(caSubjectService.updateCaSubject(caSubject));
    }

    /**
     * 删除主体管理
     */
    @PreAuthorize("@ss.hasPermi('ca:subject:remove')")
    @Log(title = "主体管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(caSubjectService.deleteCaSubjectByIds(ids));
    }
}
