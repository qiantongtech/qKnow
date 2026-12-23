/** 权限过滤后分配直显操作；树表新增下级和删除始终排在末尾。 */
export function arrangeRowActions(actions) {
    const main = actions.filter((action) => !['addChild', 'remove'].includes(action.key));
    const tail = ['addChild', 'remove'].flatMap((key) =>
        actions.filter((action) => action.key === key)
    );
    if (!tail.some((action) => action.key === 'addChild') && actions.length <= 3) {
        return { direct: [...main, ...tail], menu: [] };
    }
    const rest = main.slice(2);
    return {
        direct: main.slice(0, 2),
        menu: [
            ...rest.filter((action) => action.key === 'detail'),
            ...rest.filter((action) => action.key !== 'detail'),
            ...tail
        ]
    };
}

/** 仅删除已确认的快照。确认后重新检查状态，不扩大确认范围。 */
export async function deleteRecords({
    rows,
    canDelete,
    confirm,
    remove,
    notify,
    noun,
    loadRecord = async (row) => row,
    loadRecords,
    getDeletedCount,
    formatConfirmMessage,
    extraWarning = () => '',
    isSameDeleteScope = () => true
}) {
    const unique = [
        ...new Map(
            rows.map((row, index) => [
                row?.id == null || row.id === '' ? `missing-${index}` : String(row.id),
                { ...row }
            ])
        ).values()
    ];
    if (!unique.length) return 'empty';
    // 支持列表接口一次复核整批记录，仍严格按已选择的主键匹配。
    async function reload(records) {
        const valid = records.filter((row) => row.id != null && row.id !== '');
        if (!valid.length) return records.map(() => null);
        const latest = loadRecords
            ? await loadRecords(valid)
            : await Promise.all(valid.map((row) => loadRecord(row)));
        const byId = new Map(
            latest
                .filter((row) => row?.id != null && row.id !== '')
                .map((row) => [String(row.id), row])
        );
        return records.map((row) =>
            row.id == null || row.id === '' ? null : byId.get(String(row.id))
        );
    }
    const current = await reload(unique);
    const eligible = [];
    for (const row of current) {
        if (row && (await canDelete(row))) eligible.push(row);
    }
    const ids = eligible.map((row) => row.id);
    const blocked = unique.length - eligible.length;
    const counts = `可删除${ids.length}个，不可删除${blocked}个`;
    const question = blocked
        ? '是否删除可删除部分？'
        : ids.length === 1
          ? `是否确认删除${noun}编号为「${ids[0]}」的数据？`
          : `是否确认删除已选的${ids.length}个${noun}？`;
    // 页面可定制确认文案，未配置时沿用既有的单删、批删提示。
    const message = formatConfirmMessage
        ? formatConfirmMessage({ deletableCount: ids.length, blockedCount: blocked, noun })
        : ids.length ? `${counts}，${question}` : counts;
    try {
        await confirm(message + (ids.length ? extraWarning(eligible) : ''));
    } catch (error) {
        if (error === 'cancel' || error === 'close') return 'cancelled';
        throw error;
    }
    if (!eligible.length) {
        notify('无可删除的数据');
        return 'blocked';
    }
    const latestRecords = await reload(eligible);
    for (const [index, row] of eligible.entries()) {
        const latest = latestRecords[index];
        if (
            !latest ||
            String(latest.id) !== String(row.id) ||
            !(await canDelete(latest)) ||
            !isSameDeleteScope(row, latest)
        ) {
            notify('记录状态、权限或关联数据已变化，请重新选择后删除');
            return 'changed';
        }
    }
    const response = await remove(ids, eligible);
    const count = getDeletedCount?.(response);
    if (Number.isInteger(count) && count >= 0 && count < ids.length) {
        notify(`已删除${count}条，共${ids.length}条，请刷新后核对其余记录`);
        return 'partial';
    }
    return 'deleted';
}
