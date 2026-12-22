/** 按字段或标签读取共享列配置，让自定义列与工具栏使用同一显隐状态。 */
export function isColumnVisible(columns, key) {
    const column = columns.find((item) => item.prop === key || item.label === key);
    return !column?.hide;
}
