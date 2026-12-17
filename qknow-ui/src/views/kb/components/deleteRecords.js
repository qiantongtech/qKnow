// A confirmed snapshot is the only set of IDs that may be submitted.
export async function deleteRecords({
  rows,
  canDelete,
  confirm,
  remove,
  notify,
  refresh,
  noun,
  currentCanDelete = canDelete,
}) {
  const unique = [
    ...new Map(
      rows.map((row, index) => [
        row.id == null || row.id === "" ? `missing-${index}` : String(row.id),
        row,
      ]),
    ).values(),
  ];
  if (!unique.length) return "empty";
  const eligible = unique.filter(
    (row) => row.id != null && row.id !== "" && canDelete(row),
  );
  if (!eligible.length) {
    notify("无可删除的数据");
    return "blocked";
  }
  const ids = eligible.map((row) => row.id);
  const blocked = unique.length - ids.length;
  const message = blocked
    ? `可删除${ids.length}个，不可删除${blocked}个，是否删除可删除部分？`
    : unique.length === 1
      ? `是否确认删除${noun}编号为「${ids[0]}」的数据？`
      : `是否确认删除已选的${ids.length}个${noun}？`;
  try {
    await confirm(message);
  } catch {
    return "cancelled";
  }
  if (!eligible.every(currentCanDelete)) {
    notify("记录状态或权限已变化，请重新选择后删除");
    return "changed";
  }
  await remove(ids);
  await refresh();
  return "deleted";
}
