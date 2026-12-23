/** 文件大小按字节转换为便于阅读的单位。 */
export function formatSize(value) {
  if (value == null || value === '' || !Number.isFinite(Number(value))) return '-';
  const bytes = Math.max(Number(value), 0);
  if (bytes === 0) return '0 B';
  const units = ['B', 'KB', 'MB', 'GB', 'TB'];
  const index = Math.max(0, Math.min(Math.floor(Math.log(bytes) / Math.log(1024)), units.length - 1));
  return `${Number((bytes / 1024 ** index).toFixed(2))} ${units[index]}`;
}
