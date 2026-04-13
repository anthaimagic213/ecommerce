# Đổi từ node:18-alpine sang node:20-alpine (hoặc 22-alpine)
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM node:20-alpine AS runner
WORKDIR /app
COPY --from=build /app ./
EXPOSE 3000
CMD ["npm", "start"]