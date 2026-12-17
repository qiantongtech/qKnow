import assert from "node:assert/strict";
import { test } from "node:test";
import { deleteRecords } from "./deleteRecords.js";

function fixture(overrides = {}) {
  const calls = { messages: [], ids: [], warnings: [], refresh: 0 };
  const options = {
    rows: [],
    canDelete: (row) => row.status === 0,
    confirm: async (message) => {
      calls.messages.push(message);
    },
    remove: async (ids) => {
      calls.ids.push(ids);
    },
    notify: (message) => calls.warnings.push(message),
    refresh: async () => {
      calls.refresh++;
    },
    noun: "工具",
    ...overrides,
  };
  return { calls, options };
}

test("mixed selection confirms counts and submits only four eligible IDs", async () => {
  const rows = Array.from({ length: 10 }, (_, id) => ({
    id,
    status: id < 4 ? 0 : 1,
  }));
  const { options, calls } = fixture({ rows });
  assert.equal(await deleteRecords(options), "deleted");
  assert.deepEqual(calls.messages, [
    "可删除4个，不可删除6个，是否删除可删除部分？",
  ]);
  assert.deepEqual(calls.ids, [[0, 1, 2, 3]]);
  assert.equal(calls.refresh, 1);
});
test("empty and entirely blocked selections never submit", async () => {
  for (const rows of [[], [{ id: 1, status: 1 }], [{ status: 0 }]]) {
    const { options, calls } = fixture({ rows });
    await deleteRecords(options);
    assert.deepEqual(calls.ids, []);
    assert.deepEqual(calls.messages, []);
    assert.equal(calls.refresh, 0);
  }
});
test("cancel preserves the selection and makes no request", async () => {
  const rows = [{ id: 1, status: 0 }];
  const { options, calls } = fixture({
    rows,
    confirm: async () => {
      throw "cancel";
    },
  });
  assert.equal(await deleteRecords(options), "cancelled");
  assert.deepEqual(rows, [{ id: 1, status: 0 }]);
  assert.deepEqual(calls.ids, []);
});
test("API failure does not refresh or report success", async () => {
  const { options, calls } = fixture({
    rows: [{ id: 1, status: 0 }],
    remove: async () => {
      throw new Error("API failed");
    },
  });
  await assert.rejects(deleteRecords(options), /API failed/);
  assert.equal(calls.refresh, 0);
});
test("deduplicates IDs and keeps the confirmed snapshot when selection changes", async () => {
  const rows = [
    { id: 1, status: 0 },
    { id: 1, status: 0 },
  ];
  const { options, calls } = fixture({
    rows,
    confirm: async () => {
      rows.push({ id: 2, status: 0 });
    },
  });
  await deleteRecords(options);
  assert.deepEqual(calls.ids, [[1]]);
});
test("permission or status change during confirmation prevents submission", async () => {
  const row = { id: 1, status: 0 };
  const { options, calls } = fixture({
    rows: [row],
    confirm: async () => {
      row.status = 1;
    },
  });
  assert.equal(await deleteRecords(options), "changed");
  assert.deepEqual(calls.ids, []);
  assert.equal(calls.warnings.length, 1);
});
