# Keycloak Custom Theme Integration - Keywind

## 📚 Tổng quan

Hướng dẫn tích hợp **Keywind** - Modern Keycloak theme built với **Tailwind CSS**.

### Keywind Theme

- **GitHub:** https://github.com/lukin/keywind
- **Tech Stack:** Tailwind CSS, TypeScript, Vite
- **Features:**
  - ✅ Modern & Clean design
  - ✅ Fully responsive (Mobile/Desktop/Tablet)
  - ✅ Dark mode support
  - ✅ Accessibility (WCAG compliant)
  - ✅ Production-ready
  - ✅ No custom build required

---

## 🚀 Deployment Guide

### Prerequisites

- Keycloak 26+ running in Docker
- Git installed
- Node.js & npm (nếu muốn customize)

---

## 📋 Step-by-Step Deployment

### Step 1: Clone Keywind Repository

```bash
# Navigate to project root
cd d:\SpringbootFullSeries\7. Courses\Microservices

# Clone Keywind theme (shallow clone)
git clone --depth=1 https://github.com/lukin/keywind.git keycloak-keywind-theme
```

**Expected output:**
```
Cloning into 'keycloak-keywind-theme'...
remote: Enumerating objects: 145, done.
remote: Counting objects: 100% (145/145), done.
Receiving objects: 100% (145/145), 123.79 KiB | 828.00 KiB/s, done.
```

---

### Step 2: Verify Keycloak Container

```bash
# Check Keycloak container is running
docker ps | findstr keycloak

# Expected output:
# ac6dd633448e   quay.io/keycloak/keycloak:26.2.4   ...   0.0.0.0:8765->8080/tcp   keycloak
```

**Note:** Lưu lại **CONTAINER_ID** (ví dụ: `ac6dd633448e`)

---

### Step 3: Copy Theme to Keycloak Container

```bash
# Navigate to keywind folder
cd keycloak-keywind-theme

# Copy pre-built theme to container
docker cp theme/keywind <CONTAINER_ID>:/opt/keycloak/themes/

# Example:
docker cp theme/keywind ac6dd633448e:/opt/keycloak/themes/
```

**Expected output:**
```
Successfully copied 219kB to ac6dd633448e:/opt/keycloak/themes/
```

---

### Step 4: Verify Theme Files

```bash
# List themes directory
docker exec <CONTAINER_ID> ls -la /opt/keycloak/themes/

# Example:
docker exec ac6dd633448e ls -la /opt/keycloak/themes/

# Expected output:
# drwxr-xr-x 3 root root 4096 Nov 28 05:33 keywind
```

**Check theme structure:**
```bash
docker exec <CONTAINER_ID> find /opt/keycloak/themes/keywind -type f | head -10

# Should show files like:
# /opt/keycloak/themes/keywind/login/theme.properties
# /opt/keycloak/themes/keywind/login/resources/css/styles.css
# etc.
```

---

### Step 5: Restart Keycloak Container

```bash
# Restart to load new theme
docker restart <CONTAINER_ID>

# Example:
docker restart ac6dd633448e

# Expected output:
# ac6dd633448e
```

**Wait 30-60 seconds** for Keycloak to start.

**Check logs (optional):**
```bash
docker logs -f <CONTAINER_ID>

# Look for:
# Keycloak 26.2.4 on JVM (powered by Quarkus...) started in X.XXXs
```

---

### Step 6: Enable Theme in Admin Console

#### 6.1. Open Admin Console
```
URL: http://localhost:8765/admin
```

#### 6.2. Login
- **Username:** `admin`
- **Password:** `admin`

#### 6.3. Select Realm
- Click dropdown **top-left corner**
- Select: **`authentication-service`**

#### 6.4. Navigate to Themes
```
Left menu → Realm settings → Themes tab
```

#### 6.5. Configure Login Theme
- **Login Theme:** Dropdown → Select **`keywind`**
- **Account Theme:** (Optional) Select **`keywind`**
- **Admin Console Theme:** Leave as `keycloak.v2`
- **Email Theme:** Leave as `keycloak`

#### 6.6. Save
- Click **Save** button (blue button at bottom)

---

### Step 7: Test Theme

#### 7.1. Clear Browser Cache
```
Chrome/Edge: Ctrl + Shift + Delete
Or Hard Refresh: Ctrl + F5
```

#### 7.2. Open Login Page
```bash
# Option 1: Via your application
http://localhost:3000
→ Click "Login" button

# Option 2: Direct Account Console
http://localhost:8765/realms/authentication-service/account
```

#### 7.3. Expected Result
✅ Modern login page with:
- Clean Tailwind CSS design
- Responsive layout
- Smooth animations
- Professional look & feel

---

## 🎨 Theme Customization (Optional)

### Customize Colors

If you want to change colors, fonts, or styles:

#### 1. Navigate to theme folder:
```bash
cd keycloak-keywind-theme
```

#### 2. Install dependencies:
```bash
npm install
```

#### 3. Edit Tailwind config:
```bash
# Open tailwind.config.ts
notepad tailwind.config.ts
```

**Example - Change primary color:**
```typescript
// tailwind.config.ts
export default {
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#f0f9ff',
          100: '#e0f2fe',
          200: '#bae6fd',
          300: '#7dd3fc',
          400: '#38bdf8',
          500: '#0ea5e9',  // ← Change this
          600: '#0284c7',  // ← And this
          700: '#0369a1',
          // ...
        }
      }
    }
  }
}
```

#### 4. Build theme:
```bash
npm run build
```

**Note:** Nếu gặp TypeScript errors (như trong guide), theme vẫn có thể dùng pre-built version.

#### 5. Re-deploy:
```bash
docker cp theme/keywind ac6dd633448e:/opt/keycloak/themes/
docker restart ac6dd633448e
```

---

## 🗑️ Remove Theme

### Remove from Container:
```bash
# Remove theme folder
docker exec -u root <CONTAINER_ID> rm -rf /opt/keycloak/themes/keywind

# Example:
docker exec -u root ac6dd633448e rm -rf /opt/keycloak/themes/keywind

# Restart
docker restart ac6dd633448e
```

### Revert to Default Theme:
1. Admin Console → Realm Settings → Themes
2. **Login Theme:** Select `keycloak` or `keycloak.v2`
3. Save

### Remove local files:
```bash
cd d:\SpringbootFullSeries\7. Courses\Microservices
Remove-Item -Recurse -Force keycloak-keywind-theme
```

---

## 🐛 Troubleshooting

### Issue 1: Theme not showing in dropdown

**Cause:** Theme not loaded properly

**Solution:**
```bash
# 1. Verify theme exists
docker exec ac6dd633448e ls -la /opt/keycloak/themes/keywind

# 2. Check theme.properties file
docker exec ac6dd633448e cat /opt/keycloak/themes/keywind/login/theme.properties

# 3. Restart Keycloak
docker restart ac6dd633448e
```

---

### Issue 2: Styling not applied

**Cause:** Browser cache

**Solution:**
```bash
1. Clear all browser cache (Ctrl + Shift + Delete)
2. Hard refresh (Ctrl + F5)
3. Try incognito/private mode
4. Check Network tab: CSS files loaded?
```

---

### Issue 3: Login page broken

**Cause:** Theme files incomplete

**Solution:**
```bash
# Re-copy theme
docker cp theme/keywind ac6dd633448e:/opt/keycloak/themes/

# Restart
docker restart ac6dd633448e

# If still broken, revert to default theme temporarily
```

---

### Issue 4: Container won't restart

**Solution:**
```bash
# Check container status
docker ps -a

# View logs
docker logs ac6dd633448e --tail 50

# Force stop and start
docker stop ac6dd633448e
docker start ac6dd633448e
```

---

## 📊 Theme Structure

```
keywind/
├── login/
│   ├── theme.properties         # Theme config
│   ├── resources/
│   │   ├── css/
│   │   │   └── styles.css       # Tailwind compiled CSS
│   │   ├── js/
│   │   │   └── script.js        # Custom scripts
│   │   └── img/
│   │       └── (images)
│   ├── login.ftl                # Login page template
│   ├── register.ftl             # Registration page
│   ├── login-reset-password.ftl # Reset password page
│   └── (other .ftl templates)
│
├── account/                      # Account console theme
├── email/                        # Email templates
└── admin/                        # Admin console theme
```

---

## 🎯 Production Deployment

### Option 1: Docker Volume Mount

**docker-compose.yml:**
```yaml
version: '3.8'

services:
  keycloak:
    image: quay.io/keycloak/keycloak:26.2.4
    container_name: keycloak
    ports:
      - "8765:8080"
    environment:
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: admin
    volumes:
      # Mount theme folder
      - ./keycloak-keywind-theme/theme/keywind:/opt/keycloak/themes/keywind:ro
    command: start-dev
```

**Deploy:**
```bash
docker-compose up -d
```

---

### Option 2: Build Custom Docker Image

**Dockerfile:**
```dockerfile
FROM quay.io/keycloak/keycloak:26.2.4

# Copy Keywind theme
COPY keycloak-keywind-theme/theme/keywind /opt/keycloak/themes/keywind

# Set ownership
USER root
RUN chown -R keycloak:keycloak /opt/keycloak/themes/keywind
USER keycloak

# Build Keycloak
RUN /opt/keycloak/bin/kc.sh build

ENTRYPOINT ["/opt/keycloak/bin/kc.sh"]
```

**Build & Run:**
```bash
# Build image
docker build -t my-keycloak-with-theme:1.0.0 .

# Run
docker run -d \
  -p 8765:8080 \
  -e KEYCLOAK_ADMIN=admin \
  -e KEYCLOAK_ADMIN_PASSWORD=admin \
  --name keycloak \
  my-keycloak-with-theme:1.0.0 start-dev
```

---

## 📝 Quick Reference Commands

```bash
# Clone theme
git clone --depth=1 https://github.com/lukin/keywind.git keycloak-keywind-theme

# Check Keycloak container
docker ps | findstr keycloak

# Copy theme
docker cp keycloak-keywind-theme/theme/keywind <CONTAINER_ID>:/opt/keycloak/themes/

# Verify
docker exec <CONTAINER_ID> ls -la /opt/keycloak/themes/

# Restart Keycloak
docker restart <CONTAINER_ID>

# View logs
docker logs -f <CONTAINER_ID>

# Remove theme
docker exec -u root <CONTAINER_ID> rm -rf /opt/keycloak/themes/keywind
```

---

## ✅ Deployment Checklist

- [ ] Keycloak container running on port 8765
- [ ] Keywind theme cloned to local
- [ ] Theme copied to `/opt/keycloak/themes/keywind` in container
- [ ] Theme files verified (check with `ls -la`)
- [ ] Keycloak container restarted
- [ ] Keycloak started successfully (check logs)
- [ ] Admin Console accessible at http://localhost:8765/admin
- [ ] Theme selected in Realm Settings → Themes
- [ ] Settings saved
- [ ] Browser cache cleared
- [ ] Login page displays with new theme
- [ ] Theme renders correctly on mobile/desktop

---

## 📚 Resources

- **Keywind GitHub:** https://github.com/lukin/keywind
- **Keycloak Themes Docs:** https://www.keycloak.org/docs/latest/server_development/#_themes
- **Tailwind CSS:** https://tailwindcss.com/
- **Keycloak Server Docs:** https://www.keycloak.org/documentation

---

## 🎨 Alternative Themes

Nếu Keywind không phù hợp, có thể thử:

1. **Keycloak Default v2:** `keycloak.v2` (built-in, modern)
2. **Keycloak Base:** `base` (minimal, customize yourself)
3. **Custom Theme:** Build your own with CSS override

---

**Author:** Khanh Duc  
**Version:** 1.0.0  
**Last Updated:** November 2025  
**Keycloak Version:** 26.2.4  
**Keywind Version:** Latest
