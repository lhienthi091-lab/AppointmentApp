package com.uilover.appointment.Data

/**
 * File AppDatabase trước đây dùng Room.
 * Vì bạn đã xoá toàn bộ Room và chuyển sang dùng Firebase,
 * nên file này được giữ lại để tránh lỗi import từ các class khác.
 *
 * Hiện tại nó KHÔNG còn dùng Room nữa.
 */

class AppDatabase {

    // Bạn có thể thêm hàm custom nếu muốn dùng như "local cache"
    // Nhưng hiện tại không cần làm gì.

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = AppDatabase()
                INSTANCE = instance
                instance
            }
        }
    }
}
