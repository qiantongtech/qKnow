import { computed, unref } from 'vue';

/** 保留业务筛选条件，去除由 QtTable 内部管理的分页和排序参数。 */
export function useQtTableParams(params, managedSort = false) {
  return computed(() => {
    const filters = { ...unref(typeof params === 'function' ? params() : params) };
    delete filters.pageNum;
    delete filters.pageSize;
    if (managedSort) {
      delete filters.orderByColumn;
      delete filters.isAsc;
    }
    return filters;
  });
}
