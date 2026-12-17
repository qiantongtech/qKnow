import { ref } from 'vue';
import { checkPermi } from '@/utils/permission';
import { deleteRecords } from '@/utils/recordActions';

/** 为单删和批删共享提交锁、资格检查和确认快照。 */
export function useRecordDelete({
    proxy,
    permission,
    noun,
    remove,
    refresh,
    loadRecord,
    loadRecords,
    getDeletedCount,
    canDelete = () => true,
    extraWarning,
    isSameDeleteScope
}) {
    const deleting = ref(false);
    const allowed = () =>
        !permission || checkPermi(Array.isArray(permission) ? permission : [permission]);
    async function removeRows(rows) {
        if (deleting.value || !allowed()) return;
        deleting.value = true;
        try {
            const result = await deleteRecords({
                rows: [...rows],
                noun,
                remove,
                loadRecord,
                loadRecords,
                getDeletedCount,
                extraWarning,
                isSameDeleteScope,
                canDelete: async (row) => allowed() && (await canDelete(row)),
                confirm: (message) => proxy.$modal.confirm(message),
                notify: (message) => proxy.$modal.msgWarning(message)
            });
            if (result === 'deleted') {
                proxy.$modal.msgSuccess('删除成功');
            }
            if (result === 'deleted' || result === 'partial') {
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
