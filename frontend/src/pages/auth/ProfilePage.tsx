import React, { useState } from 'react';
import { authApi } from '../../api/authApi';
import { useAuth } from '../../context/AuthContext';

export const ProfilePage: React.FC = () => {
  const { user } = useAuth();
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (newPassword.length < 6) {
      setError('Mật khẩu mới phải có ít nhất 6 ký tự');
      return;
    }
    if (newPassword !== confirmPassword) {
      setError('Xác nhận mật khẩu mới không khớp');
      return;
    }

    setSubmitting(true);
    try {
      await authApi.changePassword({ currentPassword, newPassword });
      setSuccess('Đổi mật khẩu thành công');
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
    } catch (err: any) {
      setError(err?.message || 'Không thể đổi mật khẩu');
    } finally {
      setSubmitting(false);
    }
  };

  if (!user) return null;

  return (
    <div className="p-4">
      <div className="mb-4">
        <h4 className="fw-bold text-dark mb-1">
          <i className="fa-solid fa-id-card text-primary me-2"></i>
          Hồ sơ cá nhân & Bảo mật
        </h4>
        <p className="text-muted small mb-0">Xem thông tin tài khoản và cập nhật mật khẩu đăng nhập</p>
      </div>

      <div className="row g-4">
        <div className="col-lg-6">
          <div className="card shadow-sm border-0 h-100">
            <div className="card-header bg-white py-3">
              <h6 className="fw-bold mb-0">Thông tin tài khoản</h6>
            </div>
            <div className="card-body">
              <dl className="row mb-0">
                <dt className="col-sm-4 text-muted">Tên đăng nhập</dt>
                <dd className="col-sm-8 fw-semibold">{user.username}</dd>
                <dt className="col-sm-4 text-muted">Họ và tên</dt>
                <dd className="col-sm-8">{user.fullName}</dd>
                <dt className="col-sm-4 text-muted">Email</dt>
                <dd className="col-sm-8">{user.email}</dd>
                <dt className="col-sm-4 text-muted">Số điện thoại</dt>
                <dd className="col-sm-8">{user.phone || 'Chưa cập nhật'}</dd>
                <dt className="col-sm-4 text-muted">Phòng ban</dt>
                <dd className="col-sm-8">{user.departmentName || 'Chưa phân bổ'}</dd>
                <dt className="col-sm-4 text-muted">Vai trò</dt>
                <dd className="col-sm-8">
                  {user.roles.map((r) => (
                    <span key={r} className="badge bg-info text-dark me-1">
                      {r.replace('ROLE_', '')}
                    </span>
                  ))}
                </dd>
              </dl>
            </div>
          </div>
        </div>

        <div className="col-lg-6">
          <div className="card shadow-sm border-0 h-100">
            <div className="card-header bg-white py-3">
              <h6 className="fw-bold mb-0">Đổi mật khẩu</h6>
            </div>
            <div className="card-body">
              {error && <div className="alert alert-danger py-2">{error}</div>}
              {success && <div className="alert alert-success py-2">{success}</div>}
              <form onSubmit={handleChangePassword}>
                <div className="mb-3">
                  <label className="form-label fw-semibold">Mật khẩu hiện tại</label>
                  <input
                    type="password"
                    className="form-control"
                    value={currentPassword}
                    onChange={(e) => setCurrentPassword(e.target.value)}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label fw-semibold">Mật khẩu mới</label>
                  <input
                    type="password"
                    className="form-control"
                    minLength={6}
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label fw-semibold">Xác nhận mật khẩu mới</label>
                  <input
                    type="password"
                    className="form-control"
                    minLength={6}
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    required
                  />
                </div>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                  {submitting ? 'Đang cập nhật...' : 'Cập nhật mật khẩu'}
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
