FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci --legacy-peer-deps
COPY . .
ARG VITE_MAPS_API_KEY=""
ENV VITE_MAPS_API_KEY=$VITE_MAPS_API_KEY
RUN npm run build

FROM node:20-alpine
WORKDIR /app
COPY --from=build /app/dist ./dist
COPY --from=build /app/package*.json ./
COPY --from=build /app/server.js ./
RUN npm ci --omit=dev --legacy-peer-deps
EXPOSE 80
CMD ["node", "server.js"]
