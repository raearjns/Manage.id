package model;

public class CartItem {

    private Product product;
    private int jumlah;
    private double subtotal;

    public CartItem(Product product, int jumlah) {
        this.product = product;
        this.jumlah = jumlah;
        this.subtotal = product.getHarga() * jumlah;
    }

    public Product getProduct() {
        return product;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
        this.subtotal = product.getHarga() * jumlah;
    }

    public double getSubtotal() {
        return subtotal;
    }
}
