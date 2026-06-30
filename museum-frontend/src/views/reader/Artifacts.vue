<template>
  <div>
    <h2 class="page-title">馆藏文物检索</h2>

    <el-card shadow="never" class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="文物名称">
          <el-input v-model="searchForm.name" placeholder="模糊搜索" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="searchForm.category" placeholder="全部" clearable filterable style="width: 150px">
            <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="文物等级">
          <el-select v-model="searchForm.level" placeholder="全部" clearable style="width: 130px">
            <el-option label="一级" value="一级" />
            <el-option label="二级" value="二级" />
            <el-option label="三级" value="三级" />
          </el-select>
        </el-form-item>
        <el-form-item label="朝代">
          <el-select v-model="searchForm.dynastyName" placeholder="全部" clearable filterable style="width: 160px">
            <el-option v-for="d in dynastyOptions" :key="d.朝代编号" :label="d.朝代名称" :value="d.朝代名称" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 130px">
            <el-option label="正常" value="正常" />
            <el-option label="借出" value="借出" />
            <el-option label="内部转移" value="内部转移" />
          </el-select>
        </el-form-item>
        <el-form-item label="展厅">
          <el-select v-model="searchForm.hallName" placeholder="全部" clearable style="width: 180px">
            <el-option v-for="h in hallOptions" :key="h.展厅编号" :label="h.展厅名称" :value="h.展厅名称" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">高级查询</el-button>
          <el-button @click="handleReset">条件重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="tableData" stripe border v-loading="loading" style="width: 100%">
        <el-table-column prop="文物编号" label="文物编号" width="120" />
        <el-table-column prop="文物名称" label="文物名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="类别" label="类别" width="90" />
        <el-table-column prop="朝代名称" label="所属朝代" width="90" />
        <el-table-column prop="文物等级" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.文物等级 === '一级'" type="danger">{{ row.文物等级 }}</el-tag>
            <el-tag v-else-if="row.文物等级 === '二级'" type="warning">{{ row.文物等级 }}</el-tag>
            <el-tag v-else type="info">{{ row.文物等级 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="展厅名称" label="所在展厅" min-width="180" />
        <el-table-column prop="当前状态" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.当前状态 === '正常' ? 'success' : 'warning'">{{ row.当前状态 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="发掘来源地" label="发掘来源地" min-width="160" show-overflow-tooltip />
        <el-table-column prop="入馆日期" label="入馆日期" width="120" align="center">
          <template #default="{ row }">{{ row.入馆日期 ? row.入馆日期.substring(0, 10) : '' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleDetail(row)"><el-icon><View /></el-icon> 详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[5, 10, 20, 50]"
          :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData" @current-change="fetchData"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="文物详情" width="550px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="文物编号">{{ detailData.文物编号 }}</el-descriptions-item>
        <el-descriptions-item label="文物名称">{{ detailData.文物名称 }}</el-descriptions-item>
        <el-descriptions-item label="类别">{{ detailData.类别 }}</el-descriptions-item>
        <el-descriptions-item label="文物等级">
          <el-tag :type="detailData.文物等级 === '一级' ? 'danger' : 'info'">{{ detailData.文物等级 }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="朝代">{{ detailData.朝代名称 }}</el-descriptions-item>
        <el-descriptions-item label="所在展厅">{{ detailData.展厅名称 }}</el-descriptions-item>
        <el-descriptions-item label="发掘来源地" :span="2">{{ detailData.发掘来源地 }}</el-descriptions-item>
        <el-descriptions-item label="入馆日期" :span="2">{{ detailData.入馆日期 ? detailData.入馆日期.substring(0, 10) : '' }}</el-descriptions-item>
        <el-descriptions-item label="当前状态" :span="2">
          <el-tag :type="detailData.当前状态 === '正常' ? 'success' : 'warning'">{{ detailData.当前状态 }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <div style="margin-top: 16px">
      <el-alert title="当前为只读模式" type="info" :closable="false" show-icon>
        您以普通用户身份登录，仅支持高级组合查询与详情查看。
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { View } from '@element-plus/icons-vue'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({ name: '', category: '', level: '', dynastyName: '', status: '', hallName: '' })
const dynastyOptions = ref([])
const hallOptions = ref([])
const categoryOptions = ref(['金银器', '瓷器', '书画', '玉器', '青铜器', '陶器', '漆器', '石刻', '织绣', '家具'])

const detailVisible = ref(false)
const detailData = ref({})

const loadDynasties = async () => {
  try { const res = await request.get('/dynasties'); dynastyOptions.value = res.data || [] } catch (e) {}
}
const loadHalls = async () => {
  try { const res = await request.get('/halls/all'); hallOptions.value = res.data || [] } catch (e) {}
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/artifacts', { params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm } })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {} finally { loading.value = false }
}

const handleSearch = () => { pageNum.value = 1; fetchData() }
const handleReset = () => {
  Object.assign(searchForm, { name: '', category: '', level: '', dynastyName: '', status: '', hallName: '' })
  pageNum.value = 1; fetchData()
}

const handleDetail = async (row) => {
  try { const res = await request.get(`/artifacts/${row.文物编号}`); detailData.value = res.data; detailVisible.value = true } catch (e) {}
}

onMounted(() => { loadDynasties(); loadHalls(); fetchData() })
</script>

<style scoped>
.page-title { margin-bottom: 16px; color: #303133; font-size: 20px; }
.search-card { margin-bottom: 0; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
