import { listDaDatasource as queryDatasourceList } from './daDatasource';

/** 为同步的 QtDatasource 提供 qKnow 数据连接列表接口及统一的返回结构。 */
export async function listDaDatasource(params) {
  const response = await queryDatasourceList(params);
  return {
    ...response,
    data: {
      ...(response.data ?? {}),
      rows: response.data?.rows ?? response.rows ?? []
    }
  };
}

// qKnow 使用统一的数据连接列表，不单独区分 qData 的研发项目列表。
export const listDaDatasourceByProjectCode = listDaDatasource;
