import React, { useEffect, useState } from 'react';
import { masterDataApi } from '../../api/masterDataApi';
import { Category, Department } from '../../types';

type TabKey = 'categories' | 'departments';

export const MasterDataPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState<TabKey>('categories');
  const [categories, setCategories] = useState<Category[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [loading, setLoading] = useState(true);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [code, setCode] = useState('');
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [catRes, deptRes] = await Promise.all([
        masterDataApi.getCategories(true),
        masterDataApi.getDepartments(),
      ]);
      setCategories(catRes.data);
      setDepartments(deptRes.data);
    } catch {
      // Ignored
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const openCreateModal = () => {
    setEditingId(null);
    setCode('');
    setName('');
    setDescription('');
    setError(null);
    setIsModalOpen(true);
  };

  const openEditModal = (item: Category | Department) => {
    setEditingId(item.id);
    setCode(item.code);
    setName(item.name);
    setDescription('description' in item ? item.description || '' : '');
    setError(null);
    setIsModalOpen(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      if (activeTab === 'categories') {
        const payload = { code: code.trim(), name: name.trim(), description: description.trim() || undefined };
        if (editingId) {
          await masterDataApi.updateCategory(editingId, payload);
        } else {
          await masterDataApi.createCategory(payload);
        }
      } else {
        const payload = { code: code.trim(), name: name.trim() };
        if (editingId) {
          await masterDataApi.updateDepartment(editingId, payload);
        } else {
          await masterDataApi.createDepartment(payload);
        }
      }
      setIsModalOpen(false);
      fetchData();
    } catch (err: any) {
      setError(err?.message || 'Không thể lưu dữ liệu');
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggleStatus = async (item: Category | Department) => {
    const nextStatus = item.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
    if (!window.confirm(`Chuyển trạng thái "${item.name}" sang ${nextStatus}?`)) return;
    try {
      if (activeTab === 'categories') {
        await masterDataApi.changeCategoryStatus(item.id, nextStatus);
      } else {
        await masterDataApi.changeDepartmentStatus(item.id, nextStatus);
      }
      fetchData();
    } catch (err: any) {
      alert(err?.message || 'Lỗi cập nhật trạng thái');
    }
  };

  const rows = activeTab === 'categories' ? categories : departments;

  return (
    <div className="p-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h4 className="fw-bold text-dark mb-1">
            <i className="fa-solid fa-layer-group text-primary me-2"></i>
            Quản lý Danh mục & Phòng ban
          </h4>
          <p className="text-muted small mb-0">Cấu hình danh mục sự cố IT và danh sách phòng ban trong doanh nghiệp</p>
        </div>
        <button className="btn btn-primary shadow-sm" onClick={openCreateModal}>
          <i className="fa-solid fa-plus me-2"></i>
          {activeTab === 'categories' ? 'Thêm danh mục' : 'Thêm phòng ban'}
        </button>
      </div>

      <ul className="nav nav-tabs mb-3">
        <li className="nav-item">
          <button
            className={`nav-link fw-semibold ${activeTab === 'categories' ? 'active' : 'text-dark'}`}
            onClick={() => setActiveTab('categories')}
          >
            Danh mục sự cố ({categories.length})
          </button>
        </li>
        <li className="nav-item">
          <button
            className={`nav-link fw-semibold ${activeTab === 'departments' ? 'active' : 'text-dark'}`}
            onClick={() => setActiveTab('departments')}
          >
            Phòng ban ({departments.length})
          </button>
        </li>
      </ul>

      <div className="card shadow-sm border-0">
        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead className="table-light small text-uppercase text-muted">
              <tr>
                <th>Mã</th>
                <th>Tên</th>
                {activeTab === 'categories' && <th>Mô tả</th>}
                <th>Trạng thái</th>
                <th className="text-end">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={activeTab === 'categories' ? 5 : 4} className="text-center py-4">
                    <div className="spinner-border spinner-border-sm text-primary me-2"></div>
                    Đang tải dữ liệu...
                  </td>
                </tr>
              ) : rows.length === 0 ? (
                <tr>
                  <td colSpan={activeTab === 'categories' ? 5 : 4} className="text-center py-4 text-muted">
                    Chưa có dữ liệu
                  </td>
                </tr>
              ) : (
                rows.map((item) => (
                  <tr key={item.id}>
                    <td className="fw-bold">{item.code}</td>
                    <td>{item.name}</td>
                    {activeTab === 'categories' && (
                      <td className="text-muted small">{(item as Category).description || '-'}</td>
                    )}
                    <td>
                      <span className={`badge ${item.status === 'ACTIVE' ? 'bg-success' : 'bg-secondary'}`}>
                        {item.status === 'ACTIVE' ? 'Hoạt động' : 'Ngưng hoạt động'}
                      </span>
                    </td>
                    <td className="text-end">
                      <button
                        className="btn btn-sm btn-outline-primary me-2"
                        onClick={() => openEditModal(item)}
                      >
                        Sửa
                      </button>
                      <button
                        className={`btn btn-sm ${item.status === 'ACTIVE' ? 'btn-outline-danger' : 'btn-outline-success'}`}
                        onClick={() => handleToggleStatus(item)}
                      >
                        {item.status === 'ACTIVE' ? 'Ngưng' : 'Kích hoạt'}
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {isModalOpen && (
        <div className="modal show d-block" tabIndex={-1} style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header bg-primary text-white">
                <h5 className="modal-title fw-bold">
                  {editingId ? 'Cập nhật' : 'Thêm mới'}{' '}
                  {activeTab === 'categories' ? 'danh mục sự cố' : 'phòng ban'}
                </h5>
                <button type="button" className="btn-close btn-close-white" onClick={() => setIsModalOpen(false)}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  {error && <div className="alert alert-danger py-2">{error}</div>}
                  <div className="mb-3">
                    <label className="form-label fw-semibold">
                      Mã <span className="text-danger">*</span>
                    </label>
                    <input
                      type="text"
                      className="form-control"
                      maxLength={50}
                      placeholder={activeTab === 'categories' ? 'VD: NETWORK' : 'VD: FIN'}
                      value={code}
                      onChange={(e) => setCode(e.target.value)}
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label fw-semibold">
                      Tên <span className="text-danger">*</span>
                    </label>
                    <input
                      type="text"
                      className="form-control"
                      maxLength={activeTab === 'categories' ? 100 : 150}
                      value={name}
                      onChange={(e) => setName(e.target.value)}
                      required
                    />
                  </div>
                  {activeTab === 'categories' && (
                    <div className="mb-3">
                      <label className="form-label fw-semibold">Mô tả</label>
                      <textarea
                        className="form-control"
                        rows={3}
                        maxLength={255}
                        value={description}
                        onChange={(e) => setDescription(e.target.value)}
                      ></textarea>
                    </div>
                  )}
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)} disabled={submitting}>
                    Hủy
                  </button>
                  <button type="submit" className="btn btn-primary" disabled={submitting}>
                    {submitting ? 'Đang lưu...' : 'Lưu thông tin'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
