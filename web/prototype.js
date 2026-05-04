document.addEventListener("DOMContentLoaded", () => {
  /* ===== Toggle Groups ===== */
  const toggleGroups = document.querySelectorAll("[data-toggle-group]");
  toggleGroups.forEach((group) => {
    const buttons = group.querySelectorAll("[data-toggle-target]");
    const groupName = group.getAttribute("data-toggle-group");
    const panels = document.querySelectorAll(`[data-toggle-panel="${groupName}"]`);

    buttons.forEach((button) => {
      button.addEventListener("click", () => {
        const target = button.getAttribute("data-toggle-target");
        buttons.forEach((item) => item.classList.remove("active"));
        button.classList.add("active");
        panels.forEach((panel) => {
          panel.hidden = panel.getAttribute("data-toggle-value") !== target;
        });
      });
    });
  });

  /* ===== Toast ===== */
  const toast = document.createElement("div");
  toast.className = "toast";
  document.body.appendChild(toast);

  const showToast = (message) => {
    toast.textContent = message;
    toast.classList.add("visible");
    window.clearTimeout(showToast.timer);
    showToast.timer = window.setTimeout(() => {
      toast.classList.remove("visible");
    }, 1800);
  };

  document.querySelectorAll("[data-toast]").forEach((element) => {
    element.addEventListener("click", () => {
      showToast(element.getAttribute("data-toast"));
    });
  });

  /* ===== Editor Modal ===== */
  const modalHtml = `
    <div class="modal-overlay" id="editor-modal" aria-hidden="true">
      <div class="modal" role="dialog" aria-modal="true" aria-labelledby="editor-title">
        <div class="section-head">
          <div>
            <p class="eyebrow">任务信息</p>
            <h3 class="card-title" id="editor-title">新建任务</h3>
          </div>
          <button class="button-chip" id="editor-close" aria-label="关闭"><i class="fa-solid fa-xmark"></i></button>
        </div>
        <div class="form-grid mt-4">
          <label class="form-field">
            <span class="field-label">标题</span>
            <input class="input" id="editor-title-input" placeholder="输入任务标题" />
          </label>
          <label class="form-field">
            <span class="field-label">描述</span>
            <textarea class="textarea" id="editor-desc" placeholder="补充任务细节或注意事项"></textarea>
          </label>
          <label class="form-field">
            <span class="field-label">分类</span>
            <select class="select" id="editor-category">
              <option>工作</option>
              <option>生活</option>
              <option>学习</option>
              <option>健康</option>
            </select>
          </label>
          <div class="form-inline">
            <label class="form-field">
              <span class="field-label">日期</span>
              <input class="input" id="editor-date" type="date" />
            </label>
            <label class="form-field">
              <span class="field-label">时间</span>
              <input class="input" id="editor-time" type="time" />
            </label>
          </div>
          <div class="form-field">
            <span class="field-label">优先级</span>
            <div class="chip-group">
              <button class="button-chip" id="editor-important">重要</button>
              <button class="button-chip" id="editor-urgent">紧急</button>
              <button class="button-chip" data-toast="可在真实版本中配置重复规则">重复</button>
            </div>
          </div>
          <div class="form-field">
            <span class="field-label">颜色</span>
            <div class="color-palette">
              <button class="color-dot" style="background: var(--blue)" data-toast="已选择湖蓝"></button>
              <button class="color-dot" style="background: var(--green)" data-toast="已选择青绿"></button>
              <button class="color-dot" style="background: var(--orange)" data-toast="已选择珊瑚橙"></button>
              <button class="color-dot" style="background: var(--purple)" data-toast="已选择葡萄紫"></button>
              <button class="color-dot" style="background: var(--pink)" data-toast="已选择雾粉"></button>
            </div>
          </div>
          <button class="button-primary" id="editor-save">保存任务</button>
        </div>
      </div>
    </div>
  `;

  const modalWrapper = document.createElement("div");
  modalWrapper.innerHTML = modalHtml.trim();
  const modal = modalWrapper.firstElementChild;
  document.body.appendChild(modal);

  const openModal = () => {
    modal.classList.add("open");
    modal.setAttribute("aria-hidden", "false");
    const today = new Date().toISOString().split("T")[0];
    const now = new Date().toTimeString().slice(0, 5);
    const dateInput = document.getElementById("editor-date");
    const timeInput = document.getElementById("editor-time");
    if (dateInput && !dateInput.value) dateInput.value = today;
    if (timeInput && !timeInput.value) timeInput.value = now;
  };

  const closeModal = () => {
    modal.classList.remove("open");
    modal.setAttribute("aria-hidden", "true");
  };

  document.querySelectorAll("[data-open-editor]").forEach((btn) => {
    btn.addEventListener("click", openModal);
  });

  const fab = document.getElementById("fab-add");
  if (fab) fab.addEventListener("click", openModal);

  modal.addEventListener("click", (e) => {
    if (e.target === modal) closeModal();
  });

  const closeBtn = document.getElementById("editor-close");
  if (closeBtn) closeBtn.addEventListener("click", closeModal);

  const saveBtn = document.getElementById("editor-save");
  if (saveBtn) {
    saveBtn.addEventListener("click", () => {
      showToast("任务已保存");
      closeModal();
    });
  }

  /* ===== Profile Tab Switch from Cards ===== */
  document.querySelectorAll("[data-switch-tab]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const target = btn.getAttribute("data-toggle-target");
      const groupName = btn.getAttribute("data-toggle-group");
      if (!target || !groupName) return;
      const group = document.querySelector(`[data-toggle-group="${groupName}"]`);
      const buttons = group ? group.querySelectorAll("[data-toggle-target]") : [];
      const panels = document.querySelectorAll(`[data-toggle-panel="${groupName}"]`);
      buttons.forEach((item) => item.classList.remove("active"));
      const targetBtn = group ? group.querySelector(`[data-toggle-target="${target}"]`) : null;
      if (targetBtn) targetBtn.classList.add("active");
      panels.forEach((panel) => {
        panel.hidden = panel.getAttribute("data-toggle-value") !== target;
      });
    });
  });
});
