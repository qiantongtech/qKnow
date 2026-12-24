/** 全量列表在分页前排序。树表只排列同级节点，保留原始顺序供清除排序时恢复。 */
const collator = new Intl.Collator('zh-CN', { numeric: true });

export function sortTableRows(rows, { orderByColumn, isAsc } = {}) {
  if (!orderByColumn || !isAsc || !rows?.length) return rows;
  const direction = isAsc === 'ascending' || isAsc === 'asc' ? 1 : -1;

  function compare(a, b) {
    const left = a[orderByColumn];
    const right = b[orderByColumn];
    if (left == null || right == null) return Number(left == null) - Number(right == null);
    if (orderByColumn === 'createTime') {
      const timestamp = value => typeof value === 'string' && !/^\d+$/.test(value)
        ? Date.parse(value) : Number(value);
      const difference = timestamp(left) - timestamp(right);
      if (Number.isFinite(difference)) return direction * difference;
    }
    if (typeof left === 'number' && typeof right === 'number') return direction * (left - right);
    return direction * collator.compare(left, right);
  }

  function sortLevel(items) {
    return items.map(row => Array.isArray(row.children) && row.children.length
      ? { ...row, children: sortLevel(row.children) }
      : row
    ).sort(compare);
  }

  return sortLevel(rows);
}
