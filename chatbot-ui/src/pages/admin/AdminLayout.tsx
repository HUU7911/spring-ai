import { NavLink, Outlet } from 'react-router-dom'

export function AdminLayout() {
  return (
    <div className="page">
      <div className="page-inner">
        <h1>Quản trị</h1>
        <nav className="tabs" aria-label="Mục quản trị">
          <NavLink to="users">Người dùng</NavLink>
          <NavLink to="roles">Vai trò</NavLink>
          <NavLink to="permissions">Quyền</NavLink>
        </nav>
        <Outlet />
      </div>
    </div>
  )
}
