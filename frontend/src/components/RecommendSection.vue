<template>
  <div class="section">
    <div class="section-header">
      <span class="sec-icon" :style="{ background: color, boxShadow: `0 4px 12px ${color}55` }">{{ title }}</span>
      <span class="sec-title">{{ title }} · 冲刺</span>
      <span class="sec-count">{{ items.length }} 个志愿</span>
    </div>
    <div v-if="items.length" class="group-table">
      <div v-for="item in items" :key="item.groupId" class="group-row">
        <div class="g-school">{{ item.schoolName }}</div>
        <div class="g-group">{{ item.groupName || item.groupNo }}</div>
        <div class="g-req">{{ item.subjectReq }}</div>
        <div class="g-score">{{ item.minScore ?? '—' }}分</div>
        <div class="g-rank">位次 {{ item.minRank ?? '—' }}</div>
        <span :class="['strategy-badge', badgeClass]">{{ item.rankGap > 0 ? '+' : '' }}{{ item.rankGap }}</span>
      </div>
    </div>
    <div v-else class="empty-tip">{{ empty }}</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ title: String, color: String, items: Array, empty: String })
const badgeClass = computed(() => ({ '冲': 'chong', '稳': 'wen', '保': 'bao' }[props.title]))
</script>

<style scoped>
.section { margin-bottom: 28px; }
.section-header { display: flex; align-items: center; gap: 10px; margin-bottom: 14px; }
.sec-icon {
  width: 30px; height: 30px; border-radius: 9px; color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 700;
}
.sec-title { font-size: 16px; font-weight: 700; }
.sec-count { font-size: 12px; color: var(--text-tertiary); }

.group-table { border: 1px solid var(--separator); border-radius: 16px; overflow: hidden; }
.group-row {
  display: grid; grid-template-columns: 1.2fr 1.6fr 0.8fr 0.7fr 0.9fr 0.7fr;
  align-items: center; gap: 10px;
  padding: 13px 16px; font-size: 13px;
  border-bottom: 1px solid rgba(0,0,0,0.05);
  transition: background 0.15s;
}
.group-row:last-child { border-bottom: none; }
.group-row:hover { background: var(--bg-subtle); }
.g-school { font-weight: 600; }
.g-group { color: var(--text-primary); }
.g-req { color: var(--text-secondary); font-size: 12px; }
.g-score { font-weight: 600; }
.g-rank { color: var(--text-secondary); font-size: 12px; }
.empty-tip { padding: 20px; text-align: center; color: var(--text-tertiary); font-size: 13px; background: var(--bg-subtle); border-radius: 16px; }

@media (max-width: 768px) {
  .group-row { grid-template-columns: 1fr 1fr; font-size: 12px; }
  .g-req, .g-rank { font-size: 11px; }
}
</style>
