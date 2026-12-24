// Fills an EMPTY smart-biz database through the REST API.
// Run with the backend started:  node seed.mjs
const BASE = process.env.API_URL ?? "http://localhost:8080";
const auth = {};

async function api(method, path, body) {
  const res = await fetch(BASE + path, {
    method,
    headers: { "Content-Type": "application/json", ...auth },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  if (!res.ok) throw new Error(`${method} ${path} -> ${res.status} ${text}`);
  return text ? JSON.parse(text) : null;
}
const post = (path, body) => api("POST", path, body);

function daysAgo(n) {
  const d = new Date();
  d.setDate(d.getDate() - n);
  const p = (x) => String(x).padStart(2, "0");
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

async function assertEmpty() {
  const paths = ["categories", "products", "customers", "suppliers", "employees", "expense-categories"];
  for (const path of paths) {
    const data = await api("GET", `/api/${path}?page=0&size=1`);
    if (data.content.length > 0) {
      throw new Error(`/api/${path} already has data. Seed only an empty database.`);
    }
  }
}

async function seed() {
  const { token } = await api("POST", "/api/auth/login",
    { username: "admin", password: process.env.ADMIN_PASSWORD });
  auth.Authorization = `Bearer ${token}`;

  await assertEmpty();

  // Categories
  const categories = {};
  for (const name of ["Groceries", "Beverages", "Stationery", "Electronics", "Household"]) {
    categories[name] = (await post("/api/categories", { name, description: `${name} items` })).id;
  }

  // Products: name, sku, category, price, cost, tax %, reorder level, unit, quantity to buy
  const productRows = [
    ["Basmati Rice 5kg", "GRO-001", "Groceries", 620, 500, 5, 20, "pcs", 80],
    ["Toor Dal 1kg", "GRO-002", "Groceries", 180, 145, 5, 30, "pcs", 100],
    ["Sunflower Oil 1L", "GRO-003", "Groceries", 160, 132, 5, 30, "pcs", 90],
    ["Filter Coffee 500g", "BEV-001", "Beverages", 320, 250, 5, 15, "pcs", 60],
    ["Green Tea 100 bags", "BEV-002", "Beverages", 280, 200, 5, 10, "box", 40],
    ["Mango Juice 1L", "BEV-003", "Beverages", 110, 82, 12, 25, "pcs", 30],
    ["A4 Paper Ream", "STA-001", "Stationery", 340, 270, 12, 20, "pcs", 70],
    ["Ball Pens (10 pack)", "STA-002", "Stationery", 90, 60, 18, 30, "box", 120],
    ["Notebook 200 pages", "STA-003", "Stationery", 70, 48, 12, 40, "pcs", 150],
    ["USB Cable Type-C", "ELE-001", "Electronics", 249, 150, 18, 20, "pcs", 60],
    ["Wireless Mouse", "ELE-002", "Electronics", 599, 420, 18, 15, "pcs", 25],
    ["LED Bulb 9W", "ELE-003", "Electronics", 120, 75, 12, 30, "pcs", 100],
    ["Detergent 2kg", "HOM-001", "Household", 390, 310, 18, 20, "pcs", 50],
    ["Dish Wash Liquid 750ml", "HOM-002", "Household", 150, 112, 18, 25, "pcs", 35],
    ["Floor Cleaner 1L", "HOM-003", "Household", 185, 138, 18, 20, "pcs", 45],
  ];
  const products = [];
  for (const [name, sku, category, price, costPrice, taxPercent, reorderLevel, unit, buy] of productRows) {
    const created = await post("/api/products", {
      name, sku, price, costPrice, taxPercent, reorderLevel, unit,
      description: `${name} (${category.toLowerCase()})`,
      categoryId: categories[category],
    });
    products.push({ id: created.id, costPrice, buy, stock: 0 });
  }

  // Suppliers
  const supplierRows = [
    ["Sri Lakshmi Traders", "Ramesh Kumar", "9845012301", "29ABCDE1234F1Z5"],
    ["Deccan Wholesale", "Farah Khan", "9845012302", "29FGHIJ5678K1Z3"],
    ["Cauvery Distributors", "Suresh Gowda", "9845012303", "29KLMNO9012P1Z7"],
  ];
  const suppliers = [];
  for (const [i, [name, contactPerson, phone, gstin]] of supplierRows.entries()) {
    const s = await post("/api/suppliers", {
      name, contactPerson, phone, gstin,
      email: `supplier${i + 1}@example.com`,
      address: "Bengaluru, Karnataka",
    });
    suppliers.push(s.id);
  }

  // Customers
  const customerNames = [
    "Anita Sharma", "Rahul Verma", "Priya Nair", "Mohammed Irfan", "Sneha Reddy",
    "Karthik Iyer", "Divya Menon", "Arjun Patel", "Meera Joshi", "Vikram Singh",
  ];
  const customers = [];
  for (const [i, name] of customerNames.entries()) {
    const c = await post("/api/customers", {
      name,
      email: `customer${i + 1}@example.com`,
      phone: String(9900000001 + i),
      address: "Bengaluru",
    });
    customers.push(c.id);
  }

  // Employees
  const employeeRows = [
    ["Asha Rao", "Store Manager", "Operations", 42000, 700],
    ["Naveen Shetty", "Sales Executive", "Sales", 24000, 420],
    ["Pooja Das", "Cashier", "Sales", 20000, 300],
    ["Imran Ali", "Inventory Assistant", "Operations", 21000, 210],
    ["Lakshmi Bhat", "Accountant", "Finance", 35000, 500],
  ];
  for (const [i, [name, designation, department, salary, joined]] of employeeRows.entries()) {
    await post("/api/employees", {
      name, designation, department, salary,
      email: `employee${i + 1}@example.com`,
      phone: String(9800000001 + i),
      joinDate: daysAgo(joined),
    });
  }

  // Purchases: received ones create the stock
  for (let group = 0; group < 3; group++) {
    const items = products.slice(group * 5, group * 5 + 5);
    const po = await post("/api/purchases", {
      supplierId: suppliers[group],
      status: "ORDERED",
      orderDate: daysAgo(90 - group),
      items: items.map((p) => ({ productId: p.id, quantity: p.buy, unitCost: p.costPrice })),
    });
    await post(`/api/purchases/${po.id}/receive`);
    items.forEach((p) => (p.stock = p.buy));
  }
  // One open order and one draft
  for (const [i, status] of ["ORDERED", "DRAFT"].entries()) {
    const p = products[i + 4];
    await post("/api/purchases", {
      supplierId: suppliers[i],
      status,
      orderDate: daysAgo(3 - i),
      items: [{ productId: p.id, quantity: 25, unitCost: p.costPrice }],
    });
  }

  // Sales spread over the last 85 days
  const sales = [];
  for (let i = 0; i < 40; i++) {
    const ago = Math.round(((39 - i) * 85) / 39);
    const items = [];
    for (let j = 0; j < 1 + (i % 3); j++) {
      const p = products[(i * 4 + j * 5) % products.length];
      const quantity = Math.min(p.stock, 2 + ((i + j) % 5));
      if (quantity > 0) {
        items.push({ productId: p.id, quantity });
        p.stock -= quantity;
      }
    }
    if (items.length === 0) continue;
    sales.push(await post("/api/sales", {
      customerId: customers[(i * 3) % customers.length],
      orderDate: daysAgo(ago),
      items,
    }));
  }

  // One cancelled sale (no invoice), then invoices and payments for most of the rest
  await post(`/api/sales/${sales[5].id}/cancel`);
  const methods = ["CASH", "UPI", "CARD", "BANK"];
  for (const [i, sale] of sales.entries()) {
    if (i === 5 || i % 8 === 7) continue; // leave a few sales without an invoice
    const invoice = await post(`/api/invoices/from-sale/${sale.id}`);
    const kind = i % 4; // 0,1 = paid in full, 2 = part paid, 3 = unpaid
    if (kind === 3) continue;
    const amount = kind === 2 ? Math.round(invoice.total * 50) / 100 : invoice.total;
    await post("/api/payments", {
      invoiceId: invoice.id,
      amount,
      method: methods[i % methods.length],
      reference: `TXN-${1000 + i}`,
    });
  }

  // Expenses
  const expenseTypes = [["Rent", 18000], ["Utilities", 3200], ["Transport", 1500], ["Salaries", 40000]];
  const expenseIds = [];
  for (const [name] of expenseTypes) {
    expenseIds.push((await post("/api/expense-categories", { name })).id);
  }
  for (let month = 0; month < 3; month++) {
    for (const [i, [name, amount]] of expenseTypes.entries()) {
      await post("/api/expenses", {
        categoryId: expenseIds[i],
        amount,
        expenseDate: daysAgo(month * 30 + i + 1),
        paymentMethod: i === 2 ? "CASH" : "BANK",
        description: `${name} payment`,
      });
    }
  }

  console.log("Seed data created.");
}

seed().catch((e) => {
  console.error(e.message);
  process.exitCode = 1;
});