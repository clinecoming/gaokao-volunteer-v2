<template>
  <div>
    <h1 class="page-title">高考志愿填报指导</h1>
    <p class="page-subtitle">基于历年录取数据的院校查询与冲稳保推荐系统</p>

    <div class="app-card">
      <div style="display: flex; gap: 16px; flex-wrap: wrap">
        <RouterLink to="/schools" class="quick-link">
          <el-icon size="28"><School /></el-icon>
          <div>
            <div style="font-weight: 600; font-size: 16px">院校查询</div>
            <div style="color: var(--text-secondary); font-size: 13px">按省份、层次、类型筛选全国院校</div>
          </div>
        </RouterLink>
        <RouterLink to="/recommend" class="quick-link">
          <el-icon size="28"><TrendCharts /></el-icon>
          <div>
            <div style="font-weight: 600; font-size: 16px">冲稳保推荐</div>
            <div style="color: var(--text-secondary); font-size: 13px">输入分数，智能生成志愿梯度方案</div>
          </div>
        </RouterLink>
        <RouterLink to="/policy" class="quick-link">
          <el-icon size="28"><ChatLineSquare /></el-icon>
          <div>
            <div style="font-weight: 600; font-size: 16px">政策问答</div>
            <div style="color: var(--text-secondary); font-size: 13px">查询招生政策与报考规则</div>
          </div>
        </RouterLink>
      </div>
    </div>

    <div class="app-card">
      <div style="font-weight: 600; font-size: 18px; margin-bottom: 12px">系统说明</div>
      <ul style="color: var(--text-secondary); font-size: 14px; padding-left: 18px; line-height: 2">
        <li>冲稳保推荐基于院校历年最低分与考生分数分差计算</li>
        <li>当前数据为演示数据，仅供展示工程链路，不代表真实录取概率</li>
        <li>填报志愿请以四川省教育考试院官方数据为准</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.quick-link {
  flex: 1;
  min-width: 200px;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  border-radius: var(--radius-md);
  background: var(--bg);
  text-decoration: none;
  color: var(--text-primary);
  transition: transform 0.2s, box-shadow 0.2s;
}
.quick-link:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(0,0,0,0.08); }
</style>
