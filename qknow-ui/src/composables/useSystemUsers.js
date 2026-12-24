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
      pendingUsers = listUserAll().then((response) => {
        const rows = response.rows || response.data?.rows || response.data || [];
        return (Array.isArray(rows) ? rows : [])
          .filter((user) => user.userId != null)
          .map((user) => ({
            value: user.userId,
            label: user.nickName || user.userName || String(user.userId),
            phone: user.phonenumber || ''
          }));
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
