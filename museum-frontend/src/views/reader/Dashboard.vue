<template>
  <div>
    <h2 class="page-title">数据看板</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6" v-for="item in statsCards" :key="item.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>文物朝代分布占比</span></template>
          <v-chart :option="dynastyChartOption" style="height: 360px" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>文物类别分布占比</span></template>
          <v-chart :option="categoryChartOption" style="height: 360px" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <!-- 展厅柱状图 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header><span>各展厅在展文物数量</span></template>
          <v-chart :option="hallChartOption" style="height: 360px" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <!-- 展厅数据表格 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header><span>展厅概览一览表</span></template>
          <el-table :data="hallData" stripe border style="width: 100%">
            <el-table-column prop="展厅编号" label="展厅编号" width="120" />
            <el-table-column prop="展厅名称" label="展厅名称" min-width="200" />
            <el-table-column prop="所在楼层" label="楼层" width="80" align="center" />
            <el-table-column prop="专属朝代名称" label="专属朝代" width="140" />
            <el-table-column prop="在展文物总数" label="在展文物总数" width="140" align="center">
              <template #default="{ row }">
                <el-tag :type="row['在展文物总数'] > 0 ? 'success' : 'info'">
                  {{ row['在展文物总数'] }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 只读提示 -->
    <div class="readonly-notice">
      <el-alert title="当前为只读模式" type="info" :closable="false" show-icon>
        <template #default>
          您以普通用户身份登录，仅可查看数据。如需操作请使用管理员账号登录。
        </template>
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import request from '../../utils/request'

use([CanvasRenderer, PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const hallData = ref([])
const dynastyData = ref([])
const categoryData = ref([])

const statsCards = computed(() => [
  { label: '展厅总数', value: hallData.value.length, color: '#409EFF' },
  { label: '在展文物总数', value: hallData.value.reduce((s, h) => s + Number(h['在展文物总数'] || 0), 0), color: '#67C23A' },
  { label: '朝代数量', value: dynastyData.value.length, color: '#E6A23C' },
  { label: '文物类别数', value: categoryData.value.length, color: '#F56C6C' }
])

const dynastyChartOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'vertical', right: 10, top: 'center' },
  series: [{
    type: 'pie', radius: ['45%', '75%'], center: ['40%', '50%'],
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{d}%' },
    data: dynastyData.value.map(d => ({ name: d.NAME || d.name, value: d.VALUE || d.value }))
  }]
}))

const categoryChartOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'vertical', right: 10, top: 'center' },
  series: [{
    type: 'pie', radius: ['45%', '75%'], center: ['40%', '50%'],
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{d}%' },
    data: categoryData.value.map(d => ({ name: d.NAME || d.name, value: d.VALUE || d.value }))
  }]
}))

const hallChartOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: hallData.value.map(h => h['展厅名称']), axisLabel: { rotate: 15 } },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    name: '在展文物数量', type: 'bar',
    data: hallData.value.map(h => h['在展文物总数']),
    itemStyle: { color: '#67C23A', borderRadius: [6, 6, 0, 0] }, barMaxWidth: 80
  }]
}))

const fetchData = async () => {
  try {
    const res = await request.get('/dashboard')
    hallData.value = res.data.hallOverview || []
    dynastyData.value = res.data.dynastyDistribution || []
    categoryData.value = res.data.categoryDistribution || []
  } catch (e) { /* handled */ }
}

onMounted(fetchData)
</script>

<style scoped>
.page-title { margin-bottom: 20px; color: #303133; font-size: 20px; }
.stats-row { margin-bottom: 16px; }
.stat-card { text-align: center; }
.stat-value { font-size: 32px; font-weight: bold; margin-bottom: 8px; }
.stat-label { font-size: 14px; color: #909399; }
.chart-card { margin-bottom: 0; }
.readonly-notice { margin-top: 20px; }
</style>
