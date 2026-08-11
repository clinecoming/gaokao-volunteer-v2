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

    <!-- 数据统计条 -->
    <div class="stats-row">
      <div class="stat-item"><div class="stat-num">32</div><div class="stat-label">收录院校</div></div>
      <div class="stat-item"><div class="stat-num">62</div><div class="stat-label">专业组</div></div>
      <div class="stat-item"><div class="stat-num">39</div><div class="stat-label">一分一段</div></div>
      <div class="stat-item"><div class="stat-num">3</div><div class="stat-label">核心功能</div></div>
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

    <!-- 使用流程 -->
    <div class="steps-card">
      <div class="info-title">三步完成志愿规划</div>
      <div class="steps">
        <div class="step">
          <div class="step-num">1</div>
          <div class="step-body"><div class="step-title">查询院校</div><div class="step-desc">按层次/类型筛选，查看历年录取分数</div></div>
        </div>
        <div class="step-arrow">→</div>
        <div class="step">
          <div class="step-num">2</div>
          <div class="step-body"><div class="step-title">输入分数</div><div class="step-desc">选择选科组合，生成冲稳保方案</div></div>
        </div>
        <div class="step-arrow">→</div>
        <div class="step">
          <div class="step-num">3</div>
          <div class="step-body"><div class="step-title">参考政策</div><div class="step-desc">查询投档规则与加分政策</div></div>
        </div>
      </div>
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

.stats-row {
  display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 14px; margin-bottom: 22px;
}
.stat-item {
  background: rgba(255,255,255,0.72);
  backdrop-filter: saturate(180%) blur(20px);
  border-radius: 16px; padding: 18px; text-align: center;
  border: 1px solid rgba(255,255,255,0.6);
  box-shadow: var(--shadow-sm);
}
.stat-num { font-size: 30px; font-weight: 700; color: var(--accent); }
.stat-label { font-size: 12px; color: var(--text-secondary); margin-top: 4px; }

.steps-card {
  background: rgba(255,255,255,0.72);
  backdrop-filter: saturate(180%) blur(20px);
  border-radius: 20px; padding: 24px 28px; margin-bottom: 20px;
  border: 1px solid rgba(255,255,255,0.6);
  box-shadow: var(--shadow-sm);
}
.steps { display: flex; align-items: center; gap: 16px; margin-top: 14px; }
.step { display: flex; align-items: center; gap: 10px; flex: 1; }
.step-num {
  width: 36px; height: 36px; border-radius: 50%; flex-shrink: 0;
  background: linear-gradient(135deg, var(--accent), #5ac8fa);
  color: #fff; font-weight: 700; display: flex; align-items: center; justify-content: center;
}
.step-title { font-size: 14px; font-weight: 600; }
.step-desc { font-size: 12px; color: var(--text-secondary); margin-top: 3px; }
.step-arrow { color: var(--text-tertiary); font-size: 18px; }

@media (max-width: 768px) {
  .hero-card { padding: 24px; }
  .hero-icon { font-size: 44px; }
  .steps { flex-direction: column; }
  .step-arrow { transform: rotate(90deg); }
}
</style>
