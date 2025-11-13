#FROM ubuntu:latest
#LABEL authors="carme"
#
#ENTRYPOINT ["top", "-b"]


FROM node:20 AS build
WORKDIR /app

COPY package*.json ./
RUN npm install


COPY . .


RUN npm run build


FROM nginx:1.27-alpine
WORKDIR /usr/share/nginx/html


RUN rm -rf ./*
COPY --from=build /app/dist .



EXPOSE 5173


CMD ["nginx", "-g", "daemon off;"]
