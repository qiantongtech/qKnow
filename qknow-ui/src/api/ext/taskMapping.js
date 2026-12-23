import { getExtSchemaAllList as listSchemas } from '@/api/ext/extSchema/schema';
import { listAttribute as listAttributes } from '@/api/ext/extSchemaAttribute/attribute';
import { listRelation as listRelations } from '@/api/ext/extSchemaRelation/relation';

/** 统一映射下拉的响应结构；versionId 透传给后端，供项目版本隔离接入。 */
export async function getExtSchemaAllList(query = {}) {
  const response = await listSchemas(query);
  const data = response.data;
  return { ...response, data: Array.isArray(data) ? data : data?.rows || data?.list || [] };
}

/** 对象类型属性沿用 qKnow 已有接口。 */
export async function listAttribute(query = {}) {
  const response = await listAttributes(query);
  const rows = Array.isArray(response.data) ? response.data : response.data?.rows || response.data?.list || [];
  return { ...response, data: { ...response.data, rows, list: rows } };
}

/** 对象类型关系沿用 qKnow 已有接口。 */
export async function listRelation(query = {}) {
  const response = await listRelations(query);
  const rows = Array.isArray(response.data) ? response.data : response.data?.rows || response.data?.list || [];
  return { ...response, data: { ...response.data, rows, list: rows } };
}
