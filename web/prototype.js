document.addEventListener("DOMContentLoaded", () => {
  const toggleGroups = document.querySelectorAll("[data-toggle-group]");

  toggleGroups.forEach((group) => {
    const buttons = group.querySelectorAll("[data-toggle-target]");
    const panels = document.querySelectorAll(`[data-toggle-panel="${group.getAttribute("data-toggle-group")}"]`);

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
});
