# 🍏 FreshCart — Frontend (React Dashboard)

Modern, responsive dashboard UI for the Fruit Shop Management System, with **two
role-based dashboards** — Customer and Admin — built on React + Vite and wired to the
`fruit_shop` backend API.

## Tech stack
- **React 18 + Vite 5**, **React Router 6** (role-protected routes)
- **Axios** (JWT auto-attached), **Recharts** (charts), **lucide-react** icons
- Custom design system in `src/index.css` · currency **INR (₹)**

## Run it
```bash
cd frontend
npm install
npm run dev          # http://localhost:5173  (proxies /api -> :8080)
```
The backend must be running (see `../backend/README.md`).

## Demo accounts
| Role  | Login (username or email)        | Password   |
|-------|----------------------------------|------------|
| Admin | `admin` / admin@fruitshop.com    | `admin123` |
| User  | `customer` / user@fruitshop.com  | `user123`  |

The login screen has one-click Admin / Customer autofill.

## Features

### Customer (`/app`)
- **Dashboard** — orders, spend, status donut, recent orders
- **Shop** — fruit grid with images, category filters, search, ratings, add-to-cart, wishlist
- **Cart** — kg quantity steppers, save-for-later, **coupon apply**, address + payment selection, checkout (COD / mock online pay)
- **Wishlist**, **Orders** (history, detail, cancel), **Addresses** (CRUD), **Profile** (edit + change password)

### Admin (`/admin`)
- **Dashboard** — revenue/orders/customers/stock KPIs, top-fruits bar chart, status donut
- **Fruits** — CRUD + stock adjustments (IN / OUT / set), category, flags
- **Categories** — CRUD
- **Orders** — filter by status, inline status workflow, detail modal
- **Coupons** — CRUD (percent / flat, limits)
- **Customers** — block/unblock, promote/demote admin, delete

## Structure
```
src/
├── api/client.js     # axios + grouped API calls (auth, fruit, cart, order, coupon, ...)
├── context/          # Auth, Cart, Toast providers
├── components/       # Layout (sidebar/topbar), Modal, StatCard, StatusBadge, ...
├── pages/
│   ├── Login, Register, Profile
│   ├── user/   # Dashboard, Shop, Cart, Wishlist, Orders, Addresses
│   └── admin/  # Dashboard, ManageFruits, ManageCategories, ManageOrders, ManageCoupons, ManageUsers
└── utils/format.js   # INR currency, kg, date helpers
```
