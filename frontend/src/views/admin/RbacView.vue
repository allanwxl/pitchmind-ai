<template>
  <section class="page rbac-page">
    <div class="page-header">
      <div>
        <p class="page-kicker">Access Control</p>
        <h1 class="page-title">权限管理</h1>
        <p class="page-subtitle">维护后台管理员、角色和权限关系，先完成运营分工底座，再逐步接入细粒度接口拦截。</p>
      </div>
      <el-button v-if="activeTab === 'users'" type="primary" :icon="Plus" @click="openUserCreate">新增管理员</el-button>
      <el-button v-else-if="activeTab === 'roles'" type="primary" :icon="Plus" @click="openRoleCreate">新增角色</el-button>
    </div>

    <div class="summary-grid">
      <div class="summary-card">
        <span>管理员</span>
        <strong>{{ users.length }}</strong>
        <small>后台账号总数</small>
      </div>
      <div class="summary-card">
        <span>角色</span>
        <strong>{{ roles.length }}</strong>
        <small>运营岗位分组</small>
      </div>
      <div class="summary-card">
        <span>权限</span>
        <strong>{{ permissions.length }}</strong>
        <small>菜单与动作权限</small>
      </div>
      <div class="summary-card">
        <span>启用角色</span>
        <strong>{{ enabledRoles }}</strong>
        <small>可分配角色</small>
      </div>
    </div>

    <div class="modern-panel panel-pad">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="管理员" name="users">
          <el-table :data="users" v-loading="loading">
            <el-table-column prop="username" label="用户名" min-width="130" />
            <el-table-column prop="nickname" label="昵称" min-width="130" />
            <el-table-column label="角色" min-width="220">
              <template #default="{ row }">
                <el-tag v-for="roleName in row.roleNames" :key="roleName" effect="plain">{{ roleName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <span :class="['status-pill', row.status === 1 ? '' : 'is-off']">{{ row.status === 1 ? '启用' : '停用' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="lastLoginAt" label="最后登录" min-width="170" />
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :icon="Pencil" @click="openUserEdit(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="角色" name="roles">
          <el-table :data="roles" v-loading="loading">
            <el-table-column prop="roleCode" label="编码" min-width="150" />
            <el-table-column prop="roleName" label="名称" min-width="140" />
            <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
            <el-table-column label="权限数" width="100">
              <template #default="{ row }">{{ row.permissionIds.length }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <span :class="['status-pill', row.status === 1 ? '' : 'is-off']">{{ row.status === 1 ? '启用' : '停用' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :icon="Pencil" @click="openRoleEdit(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="权限" name="permissions">
          <el-table :data="permissions" v-loading="loading">
            <el-table-column prop="permissionName" label="权限名称" min-width="140" />
            <el-table-column prop="permissionCode" label="权限编码" min-width="180" />
            <el-table-column prop="permissionType" label="类型" width="100" />
            <el-table-column prop="routePath" label="路由" min-width="170" />
            <el-table-column prop="apiPattern" label="接口范围" min-width="220" show-overflow-tooltip />
            <el-table-column prop="sortOrder" label="排序" width="80" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="userDialogVisible" :title="editingUserId ? '编辑管理员' : '新增管理员'" width="680px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="用户名"><el-input v-model="userForm.username" /></el-form-item>
          <el-form-item label="昵称"><el-input v-model="userForm.nickname" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="userForm.password" show-password :placeholder="editingUserId ? '留空则不修改' : '新增管理员必填'" /></el-form-item>
          <el-form-item label="状态"><el-switch v-model="userForm.enabled" /></el-form-item>
          <el-form-item class="full" label="角色">
            <el-select v-model="userForm.roleIds" multiple clearable>
              <el-option v-for="role in roles" :key="role.id" :label="role.roleName" :value="role.id" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleDialogVisible" :title="editingRoleId ? '编辑角色' : '新增角色'" width="760px" append-to-body align-center>
      <el-form label-position="top">
        <div class="dialog-grid">
          <el-form-item label="角色编码"><el-input v-model="roleForm.roleCode" placeholder="operator" /></el-form-item>
          <el-form-item label="角色名称"><el-input v-model="roleForm.roleName" placeholder="运营人员" /></el-form-item>
          <el-form-item label="状态"><el-switch v-model="roleForm.enabled" /></el-form-item>
          <el-form-item class="full" label="描述"><el-input v-model="roleForm.description" /></el-form-item>
          <el-form-item class="full" label="权限">
            <el-select v-model="roleForm.permissionIds" multiple clearable filterable>
              <el-option v-for="permission in permissions" :key="permission.id" :label="`${permission.permissionName} / ${permission.permissionCode}`" :value="permission.id" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Pencil, Plus } from 'lucide-vue-next'
import { api } from '../../utils/api'
import type { RbacPermission, RbacRole, RbacUser } from '../../types'

const activeTab = ref('users')
const loading = ref(false)
const saving = ref(false)
const users = ref<RbacUser[]>([])
const roles = ref<RbacRole[]>([])
const permissions = ref<RbacPermission[]>([])
const userDialogVisible = ref(false)
const roleDialogVisible = ref(false)
const editingUserId = ref<number | null>(null)
const editingRoleId = ref<number | null>(null)
const userForm = reactive({
  username: '',
  nickname: '',
  password: '',
  enabled: true,
  roleIds: [] as number[]
})
const roleForm = reactive({
  roleCode: '',
  roleName: '',
  description: '',
  enabled: true,
  permissionIds: [] as number[]
})

const enabledRoles = computed(() => roles.value.filter((role) => role.status === 1).length)

onMounted(loadAll)

async function loadAll() {
  loading.value = true
  try {
    const [userData, roleData, permissionData] = await Promise.all([
      api.get<RbacUser[]>('/admin/rbac/users'),
      api.get<RbacRole[]>('/admin/rbac/roles'),
      api.get<RbacPermission[]>('/admin/rbac/permissions')
    ])
    users.value = userData
    roles.value = roleData
    permissions.value = permissionData
  } finally {
    loading.value = false
  }
}

function openUserCreate() {
  editingUserId.value = null
  Object.assign(userForm, { username: '', nickname: '', password: '', enabled: true, roleIds: [] })
  userDialogVisible.value = true
}

function openUserEdit(row: RbacUser) {
  editingUserId.value = row.id
  Object.assign(userForm, {
    username: row.username,
    nickname: row.nickname || '',
    password: '',
    enabled: row.status === 1,
    roleIds: [...row.roleIds]
  })
  userDialogVisible.value = true
}

async function saveUser() {
  if (!editingUserId.value && !userForm.password) {
    ElMessage.warning('新增管理员请输入密码')
    return
  }
  saving.value = true
  const payload = { ...userForm, status: userForm.enabled ? 1 : 0 }
  try {
    if (editingUserId.value) await api.put(`/admin/rbac/users/${editingUserId.value}`, payload)
    else await api.post('/admin/rbac/users', payload)
    ElMessage.success('已保存')
    userDialogVisible.value = false
    loadAll()
  } finally {
    saving.value = false
  }
}

function openRoleCreate() {
  editingRoleId.value = null
  Object.assign(roleForm, { roleCode: '', roleName: '', description: '', enabled: true, permissionIds: [] })
  roleDialogVisible.value = true
}

function openRoleEdit(row: RbacRole) {
  editingRoleId.value = row.id
  Object.assign(roleForm, {
    roleCode: row.roleCode,
    roleName: row.roleName,
    description: row.description || '',
    enabled: row.status === 1,
    permissionIds: [...row.permissionIds]
  })
  roleDialogVisible.value = true
}

async function saveRole() {
  saving.value = true
  const payload = { ...roleForm, status: roleForm.enabled ? 1 : 0 }
  try {
    if (editingRoleId.value) await api.put(`/admin/rbac/roles/${editingRoleId.value}`, payload)
    else await api.post('/admin/rbac/roles', payload)
    ElMessage.success('已保存')
    roleDialogVisible.value = false
    loadAll()
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.rbac-page :deep(.el-tag) {
  margin: 2px 4px 2px 0;
  border-radius: 999px;
  font-weight: 760;
}

.rbac-page :deep(.el-select) {
  width: 100%;
}
</style>
