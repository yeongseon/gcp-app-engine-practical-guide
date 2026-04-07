FROM mcr.microsoft.com/dotnet/sdk:8.0 AS build
WORKDIR /src

COPY AppEngineDotnetReference.csproj ./
RUN dotnet restore

COPY . ./
RUN dotnet publish AppEngineDotnetReference.csproj --configuration Release --output /app/publish

FROM mcr.microsoft.com/dotnet/aspnet:8.0 AS runtime
WORKDIR /app
ENV ASPNETCORE_URLS=http://0.0.0.0:8080

COPY --from=build /app/publish ./

ENTRYPOINT ["dotnet", "AppEngineDotnetReference.dll"]
