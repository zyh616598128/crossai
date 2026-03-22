# syntax=docker/dockerfile:1
FROM node:20-alpine AS build

WORKDIR /app

# 使用缓存挂载，避免重复下载 npm 依赖
COPY package*.json ./
RUN --mount=type=cache,target=/app/node_modules \
    npm install

COPY . .
RUN --mount=type=cache,target=/app/node_modules \
    npm run build

FROM nginx:alpine

COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
