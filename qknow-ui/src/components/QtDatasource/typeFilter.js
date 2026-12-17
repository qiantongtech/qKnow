/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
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
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

/**
 * @file QtDatasource/typeFilter.js
 * @description 规范化数据源类型条件，统一类型别名与可选范围匹配。
 */

import { DatasourceConfig } from '@/components/QtDatasource/config.js';

/** 将字符串或数组形式的类型条件转换为去空值的数组。 */
export function normalizeDatasourceType(value) {
  if (value === undefined || value === null || value === '') return [];
  const values = Array.isArray(value) ? value : [value];
  return values
    .flatMap((item) => String(item).split(','))
    .map((item) => item.trim())
    .filter(Boolean);
}

/** 将单个类型标识按大写形式加入匹配集合。 */
function addValue(target, value) {
  if (value === undefined || value === null || value === '') return;
  target.add(String(value).toUpperCase());
}

/** 将类型 key、value 及其别名加入匹配集合。 */
function addTypeValues(target, type, resolveType) {
  if (!type) return;
  if (typeof type === 'object') {
    addValue(target, type.key);
    addValue(target, type.value);
    return;
  }
  addValue(target, type);
  const config = resolveType?.(type);
  if (config) {
    addValue(target, config.key);
    addValue(target, config.value);
  }
}

/** 根据传入的类型范围创建可复用的匹配集合。 */
export function createDatasourceTypeFilter(datasourceType, resolveType) {
  const types = normalizeDatasourceType(datasourceType);
  if (!types.length) return null;
  const filter = new Set();
  types.forEach((type) => addTypeValues(filter, type, resolveType));
  return filter;
}

/** 判断数据源类型是否属于当前允许的范围。 */
export function isDatasourceTypeAllowed(type, filter, resolveType) {
  if (!filter?.size) return true;
  const candidates = new Set();
  addTypeValues(candidates, type, resolveType);
  return [...candidates].some((candidate) => filter.has(candidate));
}

/** 判断数据源类型是否被显式包含在筛选范围内。 */
export function isDatasourceTypeExplicitlyAllowed(type, filter, resolveType) {
  if (!filter?.size) return false;
  const candidates = new Set();
  addTypeValues(candidates, type, resolveType);
  return [...candidates].some((candidate) => filter.has(candidate));
}

export function isDatasourceTypeHiddenByFlag(
  type,
  flag,
  config,
  filter,
  resolveType
) {
  const rules = flag ? config?.[flag] : null;

  const typeConfig = typeof type === 'object' ? type : resolveType?.(type);
  const typeKey = typeConfig?.key ?? type;

  return Boolean(rules && rules[typeKey] === 3);
}

export function getTypeConfig(typeKey) {
  const targetTypeKey = String(typeKey || '').toUpperCase();
  return DatasourceConfig.flatMap((c) => Object.values(c.types)).find(
    (t) =>
      t.key?.toUpperCase() === targetTypeKey ||
      t.value?.toUpperCase() === targetTypeKey
  );
}
