package com.japri.pay.shoppingCart

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "cart")
data class CartEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "cart_id")
    val cartId: Int = 0,
    val invoice: String,
    val members: String,
    val price: Int = 0,
    val shipping: Int = 0,
    val total: Long = 0
)

@Entity(
    tableName = "cart_seller",
    primaryKeys = ["invoice", "seller_id"]
)
data class CartSellerEntity(
    val invoice: String,
    val name: String,
    val address: String,
    val postcode: String,
    val courier: String,
    @ColumnInfo(name = "shipping_cost")
    val shippingCost: Int,
    @ColumnInfo(name = "seller_id")
    val sellerId: String
)

@Entity(
    tableName = "cart_product",
    primaryKeys = ["invoice", "seller_id", "product_id"]
)
data class CartProductEntity(
    val invoice: String,
    @ColumnInfo(name = "seller_id")
    val sellerId: String,
    val name: String,
    val images: String,
    val price: Int,
    val qty: Int,
    val total: Int,
    @ColumnInfo(name = "product_id")
    val productId: Int
)

@Dao
interface CartDao {
    @Query("SELECT * FROM cart WHERE members = :memberId LIMIT 1")
    suspend fun findCartByMember(memberId: String): CartEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCart(cart: CartEntity): Long

    @Query("SELECT * FROM cart_seller WHERE invoice = :invoice AND seller_id = :sellerId LIMIT 1")
    suspend fun findSeller(invoice: String, sellerId: String): CartSellerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeller(seller: CartSellerEntity)

    @Query("SELECT COUNT(*) FROM cart_seller WHERE invoice = :invoice")
    suspend fun countSellerByInvoice(invoice: String): Int

    @Query("SELECT COUNT(*) FROM cart_product WHERE invoice = :invoice")
    suspend fun countProductByInvoice(invoice: String): Int

    @Query("SELECT * FROM cart_seller WHERE invoice = :invoice")
    suspend fun findSellersByInvoice(invoice: String): List<CartSellerEntity>

    @Query("SELECT * FROM cart_product WHERE invoice = :invoice AND seller_id = :sellerId")
    suspend fun findProductsBySeller(invoice: String, sellerId: String): List<CartProductEntity>

    @Query("SELECT * FROM cart_product WHERE invoice = :invoice AND seller_id = :sellerId AND product_id = :productId LIMIT 1")
    suspend fun findProduct(invoice: String, sellerId: String, productId: Int): CartProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: CartProductEntity)

    @Query("UPDATE cart_product SET qty = :qty, total = :total WHERE invoice = :invoice AND seller_id = :sellerId AND product_id = :productId")
    suspend fun updateProductQtyTotal(
        invoice: String,
        sellerId: String,
        productId: Int,
        qty: Int,
        total: Int
    )

    @Query("UPDATE cart_product SET qty = :qty, total = :total WHERE seller_id = :sellerId AND product_id = :productId")
    suspend fun updateProductQtyTotalBySeller(
        sellerId: String,
        productId: Int,
        qty: Int,
        total: Int
    )

    @Query("UPDATE cart_product SET qty = :qty, total = :total WHERE invoice = :invoice AND seller_id = :sellerId AND product_id = :productId")
    suspend fun updateProductQtyTotalByInvoiceSeller(
        invoice: String,
        sellerId: String,
        productId: Int,
        qty: Int,
        total: Int
    )

    @Query("UPDATE cart_seller SET courier = :courier, shipping_cost = :shippingCost WHERE invoice = :invoice AND seller_id = :sellerId")
    suspend fun updateSellerShipping(
        invoice: String,
        sellerId: String,
        courier: String,
        shippingCost: Int
    )

    @Query("DELETE FROM cart_product WHERE invoice = :invoice AND seller_id = :sellerId AND product_id = :productId")
    suspend fun deleteProductByInvoiceSeller(
        invoice: String,
        sellerId: String,
        productId: Int
    )

    @Query(
        """
        DELETE FROM cart_seller
        WHERE invoice = :invoice
          AND seller_id = :sellerId
          AND NOT EXISTS (
            SELECT 1 FROM cart_product
            WHERE cart_product.invoice = :invoice
              AND cart_product.seller_id = :sellerId
          )
        """
    )
    suspend fun deleteSellerIfEmpty(invoice: String, sellerId: String)

    @Query("DELETE FROM cart_product WHERE invoice = :invoice")
    suspend fun clearProductsByInvoice(invoice: String)

    @Query("DELETE FROM cart_seller WHERE invoice = :invoice")
    suspend fun clearSellersByInvoice(invoice: String)

    @Query("DELETE FROM cart WHERE invoice = :invoice")
    suspend fun clearCartByInvoice(invoice: String)
}

@Database(
    entities = [CartEntity::class, CartSellerEntity::class, CartProductEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CartDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: CartDatabase? = null

        fun getInstance(context: Context): CartDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CartDatabase::class.java,
                    "japri_cart.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
