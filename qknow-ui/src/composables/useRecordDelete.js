import { ref } from 'vue';
import { checkPermi } from '@/utils/permission';
import { deleteRecords } from '@/utils/recordActions';

/** 为单删和批删共享提交锁、资格检查和确认快照。 */
export function useRecordDelete({
    proxy,
    permission,
    noun,
    idKey,
    remove,
    refresh,
    loadRecord,
    loadRecords,
    getDeletedCount,
    canDelete = () => true,
    formatConfirmMessage,
    extraWarning,
    isSameDeleteScope,
    getScope
}) {
    const deleting = ref(false);
    const allowed = () =>
        !permission || checkPermi(Array.isArray(permission) ? permission : [permission]);
    async function removeRows(rows) {
        if (deleting.value || !allowed()) return;
        deleting.value = true;
        try {
            // 配置原生主键时统一映射为 id，并用原始行复核确认期间的状态变化。
            const selected = idKey ? rows.filter(Boolean) : [...rows];
            const records = idKey
                ? new Map(selected.map((row) => [String(row[idKey]), row]))
                : null;
            const normalizeRow = (row) => row && idKey ? { ...row, id: row[idKey] } : row;
            const scope = getScope?.();
            const inScope = () => !getScope || Object.is(scope, getScope());
            const result = await deleteRecords({
                rows: selected.map(normalizeRow),
                noun,
                remove,
                loadRecord: idKey
                    ? async (row) => normalizeRow(
                        loadRecord ? await loadRecord(row) : records.get(String(row.id))
                    )
                    : loadRecord,
                loadRecords: idKey && loadRecords
                    ? async (rows) => (await loadRecords(rows)).map(normalizeRow)
                    : loadRecords,
                getDeletedCount,
                formatConfirmMessage,
                extraWarning,
                isSameDeleteScope,
                canDelete: async (row) => inScope() && allowed() && (await canDelete(row)),
                confirm: (message) => proxy.$modal.confirm(message),
                notify: (message) => proxy.$modal.msgWarning(message)
            });
            if (result === 'deleted') {
                proxy.$modal.msgSuccess('删除成功');
            }
            if ((result === 'deleted' || result === 'partial') && inScope()) {
                try {
                    await refresh();
                } catch {
                    proxy.$modal.msgWarning('请刷新列表核对删除结果');
                }
            }
            return result;
        } catch {
            // request 的响应拦截器统一提示接口异常，不再误报删除成功。
            return 'failed';
        } finally {
            deleting.value = false;
        }
    }
    return { deleting, removeRows };
}
