<template>
  <div>
    <h2 class="page-title">文物全信息管理</h2>

    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="文物名称">
          <el-input v-model="searchForm.name" placeholder="模糊搜索" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="类别">
          <el-select v-model="searchForm.category" placeholder="全部" clearable filterable allow-create style="width: 150px">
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
            <el-option label="维修中" value="维修中" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新增文物</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="tableData" stripe border v-loading="loading" style="width: 100%">
        <el-table-column prop="文物编号" label="文物编号" width="120" />
        <el-table-column prop="文物名称" label="文物名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="类别" label="类别" width="90" />
        <el-table-column prop="朝代名称" label="所属朝代" width="90" />
        <el-table-column prop="文物等级" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.文物等级 === '一级'" type="danger">{{ row.文物等级 }}</el-tag>
            <el-tag v-else-if="row.文物等级 === '二级'" type="warning">{{ row.文物等级 }}</el-tag>
            <el-tag v-else type="info">{{ row.文物等级 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="展厅名称" label="所在展厅" min-width="160" />
        <el-table-column prop="当前状态" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.当前状态 === '正常' ? 'success' : 'warning'">{{ row.当前状态 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="入馆日期" label="入馆日期" width="120" align="center">
          <template #default="{ row }">{{ row.入馆日期 ? row.入馆日期.substring(0, 10) : '' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleDetail(row)">详情</el-button>
            <el-button size="small" type="warning" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="info" @click="handleTransfer(row)">转移</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="120px">
        <el-form-item v-if="isEdit" label="文物编号">
          <el-input v-model="form.文物编号" disabled />
        </el-form-item>
        <el-form-item label="文物名称" prop="文物名称">
          <el-input v-model="form.文物名称" placeholder="请输入文物名称" />
        </el-form-item>
        <el-form-item label="类别" prop="类别">
          <el-select v-model="form.类别" placeholder="请选择或输入类别" filterable allow-create style="width: 100%">
            <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="文物等级" prop="文物等级">
          <el-select v-model="form.文物等级" placeholder="请选择等级" style="width: 100%">
            <el-option label="一级" value="一级" />
            <el-option label="二级" value="二级" />
            <el-option label="三级" value="三级" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属朝代" prop="所属朝代编号">
          <el-select v-model="form.所属朝代编号" placeholder="请选择朝代" filterable style="width: 100%">
            <el-option v-for="d in dynastyOptions" :key="d.朝代编号" :label="d.朝代名称" :value="d.朝代编号" />
          </el-select>
        </el-form-item>
        <el-form-item label="所在展厅">
          <el-select v-model="form.当前所在展厅编号" placeholder="请选择展厅" clearable style="width: 100%">
            <el-option v-for="h in hallOptions" :key="h.展厅编号" :label="h.展厅名称" :value="h.展厅编号" />
          </el-select>
        </el-form-item>
        <el-form-item label="发掘来源地">
          <el-input v-model="form.发掘来源地" placeholder="如：陕西省西安市何家村窖藏" />
        </el-form-item>
        <el-form-item label="入馆日期" prop="入馆日期">
          <el-date-picker v-model="form.入馆日期" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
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

    <!-- 转移弹窗 -->
    <el-dialog v-model="transferVisible" title="文物转移" width="450px">
      <p style="margin-bottom:16px">将文物「<b>{{ transferArtifact.文物名称 }}</b>」转移到其他展厅：</p>
      <el-select v-model="targetHall" placeholder="请选择目标展厅" style="width: 100%">
        <el-option v-for="h in hallOptions" :key="h.展厅编号" :label="h.展厅名称" :value="h.展厅编号" />
      </el-select>
      <template #footer>
        <el-button @click="transferVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmTransfer">确认转移</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({ name: '', category: '', level: '', dynastyName: '', status: '' })
const dynastyOptions = ref([])
const hallOptions = ref([])
const categoryOptions = ref(['金银器', '瓷器', '书画', '玉器', '青铜器', '陶器', '漆器', '石刻', '织绣', '家具'])

const dialogVisible = ref(false)
const dialogTitle = ref('新增文物')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  文物编号: '', 文物名称: '', 类别: '', 文物等级: '',
  所属朝代编号: '', 当前所在展厅编号: '', 发掘来源地: '', 入馆日期: ''
})
const formRules = {
  文物名称: [{ required: true, message: '请输入文物名称', trigger: 'blur' }],
  类别: [{ required: true, message: '请选择或输入类别', trigger: 'change' }],
  文物等级: [{ required: true, message: '请选择文物等级', trigger: 'change' }],
  所属朝代编号: [{ required: true, message: '请选择朝代', trigger: 'change' }],
  入馆日期: [{ required: true, message: '请选择入馆日期', trigger: 'change' }]
}

const detailVisible = ref(false)
const detailData = ref({})

const transferVisible = ref(false)
const transferArtifact = ref({})
const targetHall = ref('')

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
  Object.assign(searchForm, { name: '', category: '', level: '', dynastyName: '', status: '' })
  pageNum.value = 1; fetchData()
}

const handleAdd = () => {
  isEdit.value = false; dialogTitle.value = '新增文物'
  Object.assign(form, { 文物编号: '', 文物名称: '', 类别: '', 文物等级: '', 所属朝代编号: '', 当前所在展厅编号: '', 发掘来源地: '', 入馆日期: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true; dialogTitle.value = '编辑文物'
  Object.assign(form, {
    文物编号: row.文物编号, 文物名称: row.文物名称, 类别: row.类别,
    文物等级: row.文物等级, 所属朝代编号: row.所属朝代编号,
    当前所在展厅编号: row.当前所在展厅编号, 发掘来源地: row.发掘来源地,
    入馆日期: row.入馆日期 ? row.入馆日期.substring(0, 10) : ''
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    if (isEdit.value) {
      await request.put(`/artifacts/${form.文物编号}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/artifacts', form)
      ElMessage.success('新增成功')
      if (form.类别 && !categoryOptions.value.includes(form.类别)) {
        categoryOptions.value.push(form.类别)
      }
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {}
}

const handleDetail = async (row) => {
  try { const res = await request.get(`/artifacts/${row.文物编号}`); detailData.value = res.data; detailVisible.value = true } catch (e) {}
}

const handleTransfer = (row) => {
  transferArtifact.value = row; targetHall.value = ''; transferVisible.value = true
}

const confirmTransfer = async () => {
  if (!targetHall.value) { ElMessage.warning('请选择目标展厅'); return }
  try {
    await request.put(`/artifacts/${transferArtifact.value.文物编号}`, { ...transferArtifact.value, 当前所在展厅编号: targetHall.value })
    ElMessage.success('转移成功')
    transferVisible.value = false
    fetchData()
  } catch (e) {}
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除文物「${row.文物名称}」吗？`, '警告', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
    await request.delete(`/artifacts/${row.文物编号}`)
    ElMessage.success('删除成功（已标记为"已注销"）')
    fetchData()
  } catch (e) {}
}

onMounted(() => { loadDynasties(); loadHalls(); fetchData() })
</script>

<style scoped>
.page-title { margin-bottom: 16px; color: #303133; font-size: 20px; }
.search-card { margin-bottom: 0; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
