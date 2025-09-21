function exitApp() {
  alert("This would close the app window in desktop platforms (like in Java).");
}

function toggleMenu(id) {
  document.querySelectorAll('.submenu').forEach(menu => {
    if (menu.id !== id) menu.style.display = 'none';
  });
  const submenu = document.getElementById(id);
  submenu.style.display = submenu.style.display === 'block' ? 'none' : 'block';
}

function showMessage(message) {
  alert(`Selected: ${message}`);
}

// Sample placeholder products
const demoProducts = [
  { brand: "BrandX", model: "Model 1", image: "https://via.placeholder.com/200x150?text=Phone" },
  { brand: "BrandY", model: "Model 2", image: "https://via.placeholder.com/200x150?text=Phone" },
  { brand: "BrandZ", model: "Model 3", image: "https://via.placeholder.com/200x150?text=Phone" },
  { brand: "BrandA", model: "Model 4", image: "https://via.placeholder.com/200x150?text=Phone" }
];

function renderProducts(containerId, products) {
  const container = document.getElementById(containerId);
  products.forEach(p => {
    const item = document.createElement('div');
    item.className = 'product-box';
    item.innerHTML = `
      <img src="${p.image}" alt="${p.brand} ${p.model}">
      <p>${p.brand} ${p.model}</p>
    `;
    item.onclick = () => alert(`Details for ${p.brand} ${p.model}`);
    container.appendChild(item);
  });
}

document.addEventListener("DOMContentLoaded", () => {
  renderProducts("phone-list", demoProducts);
  renderProducts("laptop-list", demoProducts);
  renderProducts("tablet-list", demoProducts);
});


const allBtn = document.getElementById("allBtn");
const sidebar = document.getElementById("categorySidebar");

let sidebarOpen = false;

allBtn.addEventListener("click", () => {
  sidebarOpen = !sidebarOpen;
  sidebar.classList.toggle("active", sidebarOpen);
});

