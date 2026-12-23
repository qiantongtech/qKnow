import { computed, onBeforeUnmount, onMounted, ref } from "vue";

import { listUserAll } from "@/api/system/system/user";

let pendingUsers;

/** 列表、表单和详情共用真实系统用户资料。 */
export function useSystemUsers() {
  const userOptions = ref([]);
  let disposed = false;
  const creatorPhones = computed(() => Object.fromEntries(userOptions.value.map((user) => [String(user.value), user.phone])));

  async function loadUsers() {
    if (!pendingUsers) {
      // pendingUsers = listUserAll().then((response) => {
      //   const rows = response.rows || response.data?.rows || response.data || [];
      //   return (Array.isArray(rows) ? rows : [])
      //     .filter((user) => user.userId != null)
      //     .map((user) => ({
      //       value: user.userId,
      //       label: user.nickName || user.userName || String(user.userId),
      //       phone: user.phonenumber || ''
      //     }));
      // }).finally(() => { pendingUsers = undefined; });
      const rows = [
        {
          creatorId: null,
          createBy: "吴同",
          createTime: "2026-04-20 09:32:53",
          updaterId: null,
          updateBy: null,
          updateTime: null,
          remark: "管理员",
          userId: 1,
          authId: null,
          userName: "admin",
          password: null,
          nickName: "超级管理员",
          sex: "0",
          deptId: 100,
          deptName: null,
          postName: null,
          roleName: null,
          phonenumber: "15888888888",
          email: "support@qiantong.tech",
          avatar: null,
          status: "0",
          delFlag: "0",
          loginIp: "172.31.0.1",
          loginDate: "2026-12-21T09:14:39.000+08:00",
          dept: {
            creatorId: null,
            createBy: null,
            createTime: null,
            updaterId: null,
            updateBy: null,
            updateTime: null,
            remark: null,
            deptId: 100,
            parentId: null,
            ancestors: null,
            deptName: "江苏千桐科技有限公司",
            orderNum: null,
            leader: null,
            phone: null,
            email: null,
            status: null,
            delFlag: null,
            parentName: null,
            children: [],
          },
          roles: [],
          roleIds: null,
          postIds: null,
          roleId: null,
          admin: true,
        },
        {
          creatorId: null,
          createBy: "吴同",
          createTime: "2026-06-03 14:48:53",
          updaterId: null,
          updateBy: null,
          updateTime: null,
          remark: null,
          userId: 2,
          authId: null,
          userName: "qOntology",
          password: null,
          nickName: "吴同",
          sex: "1",
          deptId: 100,
          deptName: null,
          postName: null,
          roleName: null,
          phonenumber: "13903715097",
          email: "1424384916@qq.com",
          avatar: null,
          status: "0",
          delFlag: "0",
          loginIp: "172.31.0.1",
          loginDate: "2026-12-21T13:39:35.000+08:00",
          dept: {
            creatorId: null,
            createBy: null,
            createTime: null,
            updaterId: null,
            updateBy: null,
            updateTime: null,
            remark: null,
            deptId: 100,
            parentId: null,
            ancestors: null,
            deptName: "江苏千桐科技有限公司",
            orderNum: null,
            leader: null,
            phone: null,
            email: null,
            status: null,
            delFlag: null,
            parentName: null,
            children: [],
          },
          roles: [],
          roleIds: null,
          postIds: null,
          roleId: null,
          admin: false,
        },
      ];
      pendingUsers = new Promise((resolve) => {
        const users = (Array.isArray(rows) ? rows : [])
          .filter((user) => user.userId != null)
          .map((user) => ({ value: user.userId, label: user.nickName || user.userName || String(user.userId), phone: user.phonenumber || "" }));
        resolve(users);
      }).finally(() => { pendingUsers = undefined; });
    }
    const users = await pendingUsers;
    if (!disposed) userOptions.value = users;
    return users;
  }

  onMounted(() => loadUsers().catch(() => {}));
  onBeforeUnmount(() => {
    disposed = true;
  });

  return { userOptions, creatorPhones, loadUsers };
}
