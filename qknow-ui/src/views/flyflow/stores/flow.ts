/*
 * This file is part of qKnow.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qKnow logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
 */

/**
 * @file src/views/flyflow/stores/flow.ts
 * @description Implements the flyflow stores flow.ts view and its page interactions.
 * @author guchunxiao
 * @created 2025-05-26
 */

// /*
//  * @Date: 2022-08-25 14:13:11
//  * @LastEditors: StavinLi 495727881@qq.com
//  * @LastEditTime: 2023-05-24 15:00:32
//  * @FilePath: /Workflow-Vue3/src/store/index.js
//  */
// import {defineStore} from "pinia";
// import {FormVO} from "../api/form/types";
// import {reactive} from "vue";
//
//
// export const useFlowStore = defineStore("flow", {
//     state: () => {
//         return {
// 			formValue:{
//
// 			},
//             step1: {
//                 logo: "",
//                 name: "",
//                 flowId: "",
// 				uniqueId: "",
//                 groupId: undefined,
//                 admin: reactive([]),
//                 rangeList: reactive([]),
//                 remark: "",
//             },
//             step3: {},
//             step2: [] as FormVO[],
//             step2Form: [] as FormVO[],
//             step2Pc: [] as FormVO[]
//         };
//     },
//     actions: {
// 		setFormValue(v){
// 			this.formValue=v;
// 		},
//         setStep2(p: FormVO[]) {
//             this.step2 = p;
//         },
//         setStep2Pc(p: FormVO[]) {
//             this.step2Pc = p;
//         },
//         setStep2Form(p: FormVO[]) {
//             this.step2Form = p;
//         },
//         setStep3(p: any) {
//             this.step3 = p;
//         }
//     },
// });
