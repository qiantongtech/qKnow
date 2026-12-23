import request from '@/utils/request';

/** 沿用 qOntology 的项目字典契约，后端待接入，详见 extraction-task-backend.md。 */
export function projectDict() {
  return request({ url: '/basic/project/projectDict', method: 'get' });
}

/** 查询指定项目的版本字典。 */
export function getProjectVersionDict(projectId) {
  return request({
    url: '/basic/projectVersion/projectVersionDict',
    method: 'get',
    params: { projectId }
  });
}
