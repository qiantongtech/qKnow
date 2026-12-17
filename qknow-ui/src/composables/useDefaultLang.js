/** qKnow 当前使用中文界面，为共享组件提供默认文案。 */
export default function useDefaultLang() {
  const messages = { 'common.noData': '暂无记录' };
  return {
    td(key, fallback, params) {
      const text = messages[key] ?? fallback ?? key;
      return text.replace(/\{(\w+)\}/g, (match, name) => params?.[name] ?? match);
    }
  };
}
