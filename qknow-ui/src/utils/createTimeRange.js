/** 创建时间按自然日筛选，与用户管理的日期范围控件保持一致。 */
export function createTimeSearchItem() {
  return {
    label: '创建时间',
    prop: 'createTime',
    component: {
      is: 'date-picker',
      type: 'daterange',
      valueFormat: 'YYYY-MM-DD',
      rangeSeparator: '-',
      startPlaceholder: '开始日期',
      endPlaceholder: '结束日期',
      clearable: true
    }
  };
}

/** 将选择的日期转换为接口的创建时间上下限，清空时移除旧范围。 */
export function formatCreateTimeRange({ createTime, ...query }) {
  const [begin, end] = Array.isArray(createTime) ? createTime : [];
  const filters = { ...query.params };
  delete filters.beginCreateTime;
  delete filters.endCreateTime;
  if (begin && end) {
    filters.beginCreateTime = begin + ' 00:00:00';
    filters.endCreateTime = end + ' 23:59:59';
  }
  return { ...query, params: filters };
}
