<template>
  <div>
    <h2 class="page-title">借展流转跟踪台账</h2>

    <el-card shadow="never" class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="文物编号">
          <el-input v-model="searchForm.artifactId" placeholder="如 ART-001" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operationType" placeholder="全部" clearable style="width: 140px">
            <el-option label="借出" value="借出" />
            <el-option label="内部转移" value="内部转移" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleBorrow">办理借展流转</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="tableData" stripe border v-loading="loading" style="width: 100%" :row-class-name="tableRowClassName">
        <el-table-column prop="记录流水号" label="流水号" width="90" />
        <el-table-column prop="文物编号" label="文物编号" width="120" />
        <el-table-column prop="文物名称" label="文物名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="操作人姓名" label="操作人" width="110" />
        <el-table-column prop="操作类型" label="操作类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.操作类型 === '借出' ? 'warning' : row.操作类型 === '归还' ? 'success' : 'info'">{{ row.操作类型 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="去向借展方" label="去向借展方" min-width="160" />
        <el-table-column prop="操作时间" label="操作时间" width="170" align="center">
          <template #default="{ row }">{{ row.操作时间 ? row.操作时间.substring(0, 10) : '' }}</template>
        </el-table-column>
        <el-table-column prop="预计归还时间" label="预计归还" width="120" align="center">
          <template #default="{ row }">{{ row.预计归还时间 ? row.预计归还时间.substring(0, 10) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="实际归还时间" label="实际归还" width="120" align="center">
          <template #default="{ row }">{{ row.实际归还时间 ? row.实际归还时间.substring(0, 10) : '未归还' }}</template>
        </el-table-column>
        <el-table-column prop="流转状态" label="流转状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.流转状态)" effect="dark">{{ row.流转状态 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="!row.实际归还时间" size="small" type="success" @click="handleReturn(row)">一键归还</el-button>
            <span v-else style="color: #909399; font-size: 13px">已完成</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[5, 10, 20]"
          :total="total" layout="total, sizes, prev, pager, next"
          @size-change="fetchData" @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 办理借展流转弹窗 -->
    <el-dialog v-model="borrowVisible" title="办理借展流转" width="550px" :close-on-click-modal="false">
      <el-form ref="borrowFormRef" :model="borrowForm" :rules="borrowRules" label-width="120px">
        <el-form-item label="文物" prop="artifactId">
          <el-select v-model="borrowForm.artifactId" placeholder="请选择文物" filterable style="width: 100%">
            <el-option v-for="a in artifactOptions" :key="a.文物编号" :label="a.文物编号 + ' — ' + a.文物名称" :value="a.文物编号" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作员工" prop="staffId">
          <el-select v-model="borrowForm.staffId" style="width: 100%">
            <el-option label="张馆长 (A01)" value="A01" />
            <el-option label="李主任 (A02)" value="A02" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型" prop="operationType">
          <el-select v-model="borrowForm.operationType" style="width: 100%">
            <el-option label="借出" value="借出" />
            <el-option label="内部转移" value="内部转移" />
          </el-select>
        </el-form-item>
        <el-form-item label="去向借展方" prop="borrower">
          <el-input v-model="borrowForm.borrower" placeholder="如 国家博物馆" />
        </el-form-item>
        <el-form-item label="预计归还时间" prop="expectedReturnDate">
          <el-date-picker v-model="borrowForm.expectedReturnDate" type="date" placeholder="选择预计归还日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="borrowForm.remark" type="textarea" :rows="3" placeholder="备注信息（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="borrowVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBorrow">确认办理</el-button>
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

const searchForm = reactive({ artifactId: '', operationType: '' })
const artifactOptions = ref([])

const borrowVisible = ref(false)
const borrowFormRef = ref(null)
const borrowForm = reactive({
  artifactId: '', staffId: '', operationType: '', borrower: '', expectedReturnDate: '', remark: ''
})
const borrowRules = {
  artifactId: [{ required: true, message: '请选择文物', trigger: 'change' }],
  staffId: [{ required: true, message: '请选择操作员工', trigger: 'change' }],
  operationType: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
  borrower: [{ required: true, message: '请输入去向借展方', trigger: 'blur' }],
  expectedReturnDate: [{ required: true, message: '请选择预计归还时间', trigger: 'change' }]
}

const tableRowClassName = ({ row }) => {
  if (row.流转状态 === '已逾期') return 'row-expired'
  if (row.流转状态 === '即将到期') return 'row-expiring'
  return ''
}

const statusTagType = (s) => {
  if (s === '已逾期') return 'danger'
  if (s === '即将到期') return 'warning'
  if (s === '已归还') return 'success'
  return 'info'
}

const loadArtifacts = async () => {
  try {
    const res = await request.get('/artifacts', { params: { pageNum: 1, pageSize: 100, status: '正常' } })
    artifactOptions.value = (res.data.records || []).filter(a => a.当前状态 !== '已注销')
  } catch (e) {}
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/borrow', { params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm } })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {} finally { loading.value = false }
}

const handleSearch = () => { pageNum.value = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { artifactId: '', operationType: '' }); pageNum.value = 1; fetchData() }

const handleBorrow = () => {
  Object.assign(borrowForm, { artifactId: '', staffId: '', operationType: '', borrower: '', expectedReturnDate: '', remark: '' })
  borrowVisible.value = true
}

const confirmBorrow = async () => {
  const valid = await borrowFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await request.post('/borrow', borrowForm)
    ElMessage.success('办理成功')
    borrowVisible.value = false
    loadArtifacts()
    fetchData()
  } catch (e) {}
}

const handleReturn = async (row) => {
  try {
    await ElMessageBox.confirm(`确认归还文物「${row.文物名称}」吗？归还后文物状态将自动恢复为"正常"。`, '一键归还', { type: 'success', confirmButtonText: '确认归还', cancelButtonText: '取消' })
    await request.put(`/borrow/return/${row.记录流水号}`)
    ElMessage.success('归还成功，文物状态已自动恢复为"正常"')
    loadArtifacts()
    fetchData()
  } catch (e) {}
}

onMounted(() => { loadArtifacts(); fetchData() })
</script>

<style scoped>
.page-title { margin-bottom: 16px; color: #303133; font-size: 20px; }
.search-card { margin-bottom: 0; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
:deep(.row-expired) { background-color: #fef0f0 !important; }
:deep(.row-expiring) { background-color: #fdf6ec !important; }
</style>
