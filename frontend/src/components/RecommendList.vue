<template>
  <table class="apple-table">
    <thead>
      <tr><th>院校</th><th>最低分</th><th>分差</th><th>建议</th></tr>
    </thead>
    <tbody>
      <tr v-for="item in items" :key="item.schoolId">
        <td style="font-weight: 600">{{ item.schoolName }}</td>
        <td>{{ item.latestMinScore }}</td>
        <td><span :class="['strategy-badge', strategyClass]">{{ item.scoreGap > 0 ? '+' : '' }}{{ item.scoreGap }}</span></td>
        <td style="font-size: 13px; color: var(--text-secondary)">{{ item.reason }}</td>
      </tr>
      <tr v-if="!items.length"><td colspan="4" style="text-align: center; color: var(--text-tertiary)">暂无</td></tr>
    </tbody>
  </table>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ items: Array, strategy: String })
const strategyClass = computed(() => ({
  '冲': 'chong', '稳': 'wen', '保': 'bao'
}[props.strategy]))
</script>
