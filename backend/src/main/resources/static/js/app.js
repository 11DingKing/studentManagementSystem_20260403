/**
 * 学生管理系统 - 前端脚本
 */

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    // 初始化表单验证
    initFormValidation();
    
    // 初始化提示框自动关闭
    initAlertAutoClose();
    
    // 初始化确认对话框
    initConfirmDialogs();
    
    // 高亮当前导航
    highlightCurrentNav();
    
    // 初始化仪表盘动画
    initDashboardAnimations();
});

/**
 * 初始化仪表盘动画
 */
function initDashboardAnimations() {
    // 数字滚动动画
    animateNumbers();
    
    // 进度条动画
    animateProgressBars();
}

/**
 * 数字滚动动画
 */
function animateNumbers() {
    const statValues = document.querySelectorAll('.stat-value');
    
    statValues.forEach(function(element) {
        const targetValue = parseInt(element.textContent) || 0;
        const duration = 2000; // 2秒
        const startTime = performance.now();
        
        // 使用easeOutExpo缓动函数
        function easeOutExpo(t) {
            return t === 1 ? 1 : 1 - Math.pow(2, -10 * t);
        }
        
        function updateNumber(currentTime) {
            const elapsed = currentTime - startTime;
            const progress = Math.min(elapsed / duration, 1);
            const easedProgress = easeOutExpo(progress);
            const currentValue = Math.floor(easedProgress * targetValue);
            
            element.textContent = currentValue;
            
            if (progress < 1) {
                requestAnimationFrame(updateNumber);
            } else {
                element.textContent = targetValue;
            }
        }
        
        // 重置为0并开始动画
        element.textContent = '0';
        requestAnimationFrame(updateNumber);
    });
}

/**
 * 进度条动画
 */
function animateProgressBars() {
    const progressBars = document.querySelectorAll('.progress-bar');
    
    progressBars.forEach(function(bar, index) {
        // 获取目标宽度
        const targetWidth = bar.style.width;
        
        if (targetWidth && targetWidth !== '0%') {
            // 先设置为0
            bar.classList.add('animate-width');
            
            // 延迟启动动画，创建瀑布效果
            setTimeout(function() {
                bar.classList.remove('animate-width');
                // 触发重排以确保动画生效
                void bar.offsetWidth;
                bar.style.width = targetWidth;
            }, 100 + index * 150);
        }
    });
}

/**
 * 初始化表单验证
 */
function initFormValidation() {
    const forms = document.querySelectorAll('.needs-validation');
    
    forms.forEach(function(form) {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });
}

/**
 * 初始化提示框自动关闭
 */
function initAlertAutoClose() {
    const alerts = document.querySelectorAll('.alert-dismissible');
    
    alerts.forEach(function(alert) {
        setTimeout(function() {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });
}

/**
 * 初始化确认对话框
 */
function initConfirmDialogs() {
    const deleteButtons = document.querySelectorAll('[data-confirm]');
    
    deleteButtons.forEach(function(button) {
        button.addEventListener('click', function(event) {
            event.preventDefault();
            const message = button.getAttribute('data-confirm') || '确定要执行此操作吗？';
            const form = button.closest('form');
            
            showConfirm(message, function() {
                if (form) {
                    form.submit();
                }
            });
        });
    });
    
    // 处理表单的onsubmit确认
    const confirmForms = document.querySelectorAll('form[data-confirm-message]');
    confirmForms.forEach(function(form) {
        form.addEventListener('submit', function(event) {
            event.preventDefault();
            const message = form.getAttribute('data-confirm-message');
            
            showConfirm(message, function() {
                // 移除事件监听器避免循环
                form.removeEventListener('submit', arguments.callee);
                form.submit();
            });
        });
    });
}

/**
 * 高亮当前导航
 */
function highlightCurrentNav() {
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll('.navbar-nav .nav-link');
    
    navLinks.forEach(function(link) {
        const href = link.getAttribute('href');
        if (href && currentPath.startsWith(href) && href !== '/') {
            link.classList.add('active');
        } else if (href === '/' && currentPath === '/') {
            link.classList.add('active');
        }
    });
}

/**
 * 显示加载状态
 */
function showLoading(button) {
    const originalText = button.innerHTML;
    button.disabled = true;
    button.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>处理中...';
    return originalText;
}

/**
 * 隐藏加载状态
 */
function hideLoading(button, originalText) {
    button.disabled = false;
    button.innerHTML = originalText;
}

/**
 * 显示消息提示
 */
function showMessage(message, type = 'success') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
    alertDiv.setAttribute('role', 'alert');
    alertDiv.innerHTML = `
        <i class="bi bi-${type === 'success' ? 'check-circle' : 'exclamation-triangle'} me-2"></i>
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    
    const mainContent = document.querySelector('.main-content');
    if (mainContent) {
        mainContent.insertBefore(alertDiv, mainContent.firstChild);
        
        setTimeout(function() {
            const bsAlert = new bootstrap.Alert(alertDiv);
            bsAlert.close();
        }, 5000);
    }
}

/**
 * 显示确认对话框
 */
function showConfirm(message, onConfirm, onCancel) {
    // 创建模态框
    const modalId = 'confirmModal_' + Date.now();
    const modalHtml = `
        <div class="modal fade" id="${modalId}" tabindex="-1" data-bs-backdrop="static">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header border-0 pb-0">
                        <h5 class="modal-title">
                            <i class="bi bi-exclamation-circle text-warning me-2"></i>确认操作
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body py-4">
                        <p class="mb-0">${message}</p>
                    </div>
                    <div class="modal-footer border-0 pt-0">
                        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">
                            <i class="bi bi-x-lg me-1"></i>取消
                        </button>
                        <button type="button" class="btn btn-primary" id="${modalId}_confirm">
                            <i class="bi bi-check-lg me-1"></i>确定
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `;
    
    // 添加到页面
    document.body.insertAdjacentHTML('beforeend', modalHtml);
    
    const modalElement = document.getElementById(modalId);
    const modal = new bootstrap.Modal(modalElement);
    
    // 确定按钮事件
    document.getElementById(modalId + '_confirm').addEventListener('click', function() {
        modal.hide();
        if (onConfirm) onConfirm();
    });
    
    // 模态框关闭后移除
    modalElement.addEventListener('hidden.bs.modal', function() {
        modalElement.remove();
        if (onCancel) onCancel();
    });
    
    modal.show();
}

/**
 * 格式化日期
 */
function formatDate(date, format = 'YYYY-MM-DD') {
    const d = new Date(date);
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    const hours = String(d.getHours()).padStart(2, '0');
    const minutes = String(d.getMinutes()).padStart(2, '0');
    const seconds = String(d.getSeconds()).padStart(2, '0');
    
    return format
        .replace('YYYY', year)
        .replace('MM', month)
        .replace('DD', day)
        .replace('HH', hours)
        .replace('mm', minutes)
        .replace('ss', seconds);
}
