<template>
  <div>
    <h2 class="page-title">展厅状态管理</h2>

    <el-card shadow="never">
      <div style="margin-bottom: 16px">
        <el-button type="primary" @click="handleAdd">新增展厅</el-button>
        <el-button @click="fetchData">刷新</el-button>
      </div>

      <el-table :data="tableData" stripe border v-loading="loading" style="width: 100%">
        <el-table-column prop="展厅编号" label="展厅编号" width="120" />
        <el-table-column prop="展厅名称" label="展厅名称" min-width="220" />
        <el-table-column prop="所在楼层" label="楼层" width="80" align="center" />
        <el-table-column prop="面积" label="面积(m²)" width="110" align="center" />
        <el-table-column prop="负责人工号" label="负责人工号" width="130" />
        <el-table-column label="专属朝代" width="120" align="center">
          <template #default="{ row }">
            {{ getDynastyName(row.专属朝代编号) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button size="small" type="warning" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="120px">
        <el-form-item v-if="isEdit" label="展厅编号">
          <el-input v-model="form.展厅编号" disabled />
        </el-form-item>
        <el-form-item label="展厅名称" prop="展厅名称">
          <el-input v-model="form.展厅名称" placeholder="如 102唐代玉器展厅" />
        </el-form-item>
        <el-form-item label="所在楼层" prop="所在楼层">
          <el-input-number v-model="form.所在楼层" :min="1" :max="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="面积(m²)">
          <el-input-number v-model="form.面积" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="负责人工号" prop="负责人工号">
          <el-select v-model="form.负责人工号" style="width: 100%">
            <el-option label="张馆长 (A01)" value="A01" />
            <el-option label="李主任 (A02)" value="A02" />
          </el-select>
        </el-form-item>
        <el-form-item label="专属朝代" prop="专属朝代编号">
          <el-select v-model="form.专属朝代编号" placeholder="请选择朝代" filterable style="width: 100%">
            <el-option v-for="d in dynastyOptions" :key="d.朝代编号" :label="d.朝代名称" :value="d.朝代编号" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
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

const dynastyOptions = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增展厅')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  展厅编号: '', 展厅名称: '', 所在楼层: 1, 面积: null,
  负责人工号: '', 专属朝代编号: null
})
const formRules = {
  展厅名称: [{ required: true, message: '请输入展厅名称', trigger: 'blur' }],
  所在楼层: [{ required: true, message: '请输入所在楼层', trigger: 'blur' }],
  负责人工号: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

const getDynastyName = (id) => {
  const d = dynastyOptions.value.find(d => d.朝代编号 === id)
  return d ? d.朝代名称 : ''
}

const loadDynasties = async () => {
  try {
    const res = await request.get('/dynasties')
    dynastyOptions.value = res.data || []
  } catch (e) { /* handled */ }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/halls', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value }
    })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ } finally { loading.value = false }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增展厅'
  Object.assign(form, { 展厅编号: '', 展厅名称: '', 所在楼层: 1, 面积: null, 负责人工号: '', 专属朝代编号: null })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑展厅'
  Object.assign(form, {
    展厅编号: row.展厅编号, 展厅名称: row.展厅名称,
    所在楼层: row.所在楼层, 面积: row.面积,
    负责人工号: row.负责人工号, 专属朝代编号: row.专属朝代编号
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    if (isEdit.value) {
      await request.put(`/halls/${form.展厅编号}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/halls', form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) { /* handled */ }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除展厅「${row.展厅名称}」吗？`, '警告', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消'
    })
    await request.delete(`/halls/${row.展厅编号}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) { /* canceled or error */ }
}

onMounted(() => {
  loadDynasties()
  fetchData()
})
</script>

<style scoped>
.page-title { margin-bottom: 16px; color: #303133; font-size: 20px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
