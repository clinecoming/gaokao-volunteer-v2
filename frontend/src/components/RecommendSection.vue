<template>
  <div style="margin-bottom: 20px">
    <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 10px">
      <span class="sec-dot" :style="{ background: color }"></span>
      <span style="font-size: 15px; font-weight: 700">{{ title }}</span>
      <span style="font-size: 12px; color: var(--text-tertiary)">{{ items.length }} 个志愿</span>
    </div>
    <table v-if="items.length" class="apple-table">
      <thead>
        <tr>
          <th>院校</th><th>专业组</th><th>选科要求</th><th>计划</th><th>最低分</th><th>最低位次</th><th>位次差</th><th>建议</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in items" :key="item.groupId">
          <td style="font-weight: 600">{{ item.schoolName }}</td>
          <td>{{ item.groupName || item.groupNo }}</td>
          <td style="font-size: 12px">{{ item.subjectReq }}</td>
          <td>{{ item.planCount ?? '—' }}</td>
          <td>{{ item.minScore ?? '—' }}</td>
          <td>{{ item.minRank ?? '—' }}</td>
          <td>
            <span :class="['strategy-badge', badgeClass]">
              {{ item.rankGap > 0 ? '+' : '' }}{{ item.rankGap }}
            </span>
          </td>
          <td style="font-size: 12px; color: var(--text-secondary)">{{ item.reason }}</td>
        </tr>
      </tbody>
    </table>
    <div v-else class="empty-tip">{{ empty }}</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ title: String, color: String, items: Array, empty: String })
const badgeClass = computed(() => ({ '冲': 'chong', '稳': 'wen', '保': 'bao' }[props.title]))
</script>

<style scoped>
.sec-dot { width: 10px; height: 10px; border-radius: 50%; display: inline-block; }
.empty-tip { padding: 16px; text-align: center; color: var(--text-tertiary); font-size: 13px; background: var(--bg); border-radius: var(--radius-md); }
</style>
