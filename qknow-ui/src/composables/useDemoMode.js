import { onActivated, onMounted, ref } from 'vue';

import { getConfigKey } from '@/api/system/system/config';

const DEMO_MODE_CONFIG_KEY = 'sys.login.demoModel';

export default function useDemoMode() {
    const isDemo = ref(false);
    let loading = false;

    async function loadDemoMode() {
        if (loading) {
            return;
        }
        loading = true;
        isDemo.value = false;
        try {
            const response = await getConfigKey(DEMO_MODE_CONFIG_KEY);
            // 参数查询接口将字符串参数值放在 msg 中。
            isDemo.value = String(response.msg).trim().toLowerCase() === 'true';
        } catch {
            isDemo.value = false;
        } finally {
            loading = false;
        }
    }

    onMounted(loadDemoMode);
    onActivated(loadDemoMode);
    return isDemo;
}
