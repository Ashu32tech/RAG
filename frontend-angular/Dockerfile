# Build stage
FROM node:18-alpine AS build
WORKDIR /app
COPY package.json ./
RUN npm install --legacy-peer-deps
COPY . .
RUN npx -y @angular/cli@17.3.6 build --configuration production

# Serve with nginx
FROM nginx:stable-alpine
COPY --from=build /app/dist/chatboat-ui /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
