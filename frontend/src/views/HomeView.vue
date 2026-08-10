<template>
  <div>
    <h1 class="page-title">高考志愿填报指导</h1>
    <p class="page-subtitle">基于真实录取数据的院校查询与冲稳保推荐</p>

    <div class="hero-card">
      <div class="hero-text">
        <div class="hero-badge">2025 新高考 · 四川</div>
        <div class="hero-title">让每一分都有价值</div>
        <div class="hero-desc">按 3+1+2 选科、院校专业组、位次法为你科学规划志愿梯度</div>
      </div>
      <div class="hero-icon">🎓</div>
    </div>

    <div class="feature-grid">
      <RouterLink to="/schools" class="feature-card">
        <div class="feature-icon" style="background: linear-gradient(135deg,#0071e3,#5ac8fa)">
          <el-icon><School /></el-icon>
        </div>
        <div class="feature-name">院校查询</div>
        <div class="feature-desc">按省份、层次、类型筛选全国院校，查看录取分数</div>
        <div class="feature-arrow">→</div>
      </RouterLink>

      <RouterLink to="/recommend" class="feature-card">
        <div class="feature-icon" style="background: linear-gradient(135deg,#34c759,#a8e063)">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="feature-name">冲稳保推荐</div>
        <div class="feature-desc">输入分数与选科，智能生成梯度志愿方案</div>
        <div class="feature-arrow">→</div>
      </RouterLink>

      <RouterLink to="/policy" class="feature-card">
        <div class="feature-icon" style="background: linear-gradient(135deg,#ff9f0a,#ffd60a)">
          <el-icon><ChatLineSquare /></el-icon>
        </div>
        <div class="feature-name">政策问答</div>
        <div class="feature-desc">查询招生政策、投档规则、加分政策</div>
        <div class="feature-arrow">→</div>
      </RouterLink>
    </div>

    <div class="app-card">
      <div class="info-title">数据说明</div>
      <ul class="info-list">
        <li>收录四川本科院校 <strong>32 所</strong>、专业组 <strong>62 个</strong>、一分一段表 <strong>39 段</strong></li>
        <li>推荐基于 2025 四川新高考规则（3+1+2 · 院校专业组 · 位次法）</li>
        <li>数据为公开信息整理，填报请以四川省教育考试院为准</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.hero-card {
  display: flex; justify-content: space-between; align-items: center;
  padding: 36px 40px; margin-bottom: 24px;
  border-radius: var(--radius-xl);
  background: linear-gradient(135deg, #f0f6ff, #f5fbf2);
  border: 1px solid rgba(0, 113, 227, 0.08);
}
.hero-badge {
  display: inline-block; padding: 4px 14px; border-radius: 980px;
  background: var(--accent-soft); color: var(--accent);
  font-size: 12px; font-weight: 600; margin-bottom: 12px;
}
.hero-title { font-size: 30px; font-weight: 700; letter-spacing: -0.02em; margin-bottom: 8px; }
.hero-desc { font-size: 15px; color: var(--text-secondary); }
.hero-icon { font-size: 64px; margin-left: 24px; }

.feature-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 18px; margin-bottom: 24px; }
.feature-card {
  background: var(--bg-elev); border-radius: var(--radius-lg);
  padding: 28px 26px; text-decoration: none; color: var(--text-primary);
  border: 1px solid rgba(0,0,0,0.04);
  box-shadow: var(--shadow-sm); position: relative;
  transition: all 0.3s;
}
.feature-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-lg); }
.feature-icon {
  width: 52px; height: 52px; border-radius: 14px; color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 24px; margin-bottom: 16px;
  box-shadow: 0 6px 16px rgba(0,0,0,0.15);
}
.feature-name { font-size: 17px; font-weight: 700; margin-bottom: 6px; }
.feature-desc { font-size: 13px; color: var(--text-secondary); line-height: 1.5; }
.feature-arrow {
  position: absolute; right: 20px; bottom: 20px;
  font-size: 18px; color: var(--text-tertiary); transition: all 0.2s;
}
.feature-card:hover .feature-arrow { color: var(--accent); transform: translateX(4px); }
.info-title { font-size: 16px; font-weight: 700; margin-bottom: 10px; }
.info-list { padding-left: 18px; color: var(--text-secondary); font-size: 13px; line-height: 2; }
.info-list strong { color: var(--text-primary); }

@media (max-width: 768px) {
  .hero-card { padding: 24px; }
  .hero-icon { font-size: 44px; }
}
</style>
