using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace EAgriTradeAPI.Migrations
{
    /// <inheritdoc />
    public partial class RemoveAdminSeed : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DeleteData(
                table: "Users",
                keyColumn: "UserId",
                keyValue: 1);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.InsertData(
                table: "Users",
                columns: new[] { "UserId", "Address", "CreatedAt", "Email", "IsActive", "Name", "PasswordHash", "Phone", "Role", "UpdatedAt" },
                values: new object[] { 1, "Admin Office", new DateTime(2026, 1, 1, 0, 0, 0, 0, DateTimeKind.Utc), "admin@eagritrade.com", true, "Admin User", "$2a$11$N7hZHZFYLGvScWZJGZxfhO5hPJKJKVYFZHZJGZxfhO5hPJKJKVYFZO", "1234567890", "Admin", null });
        }
    }
}
