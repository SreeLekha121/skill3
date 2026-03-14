package com.inventory.main;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.inventory.entity.Product;
import com.inventory.util.HibernateUtil;

public class HQLDemo 
{
    public static void main(String[] args) 
    {
        insertProducts();

        System.out.println("\n===== PRODUCTS SORTED BY PRICE ASC =====");
        getProductsByPriceAsc();

        System.out.println("\n===== PRODUCTS SORTED BY PRICE DESC =====");
        getProductsByPriceDesc();

        System.out.println("\n===== PRODUCTS SORTED BY QUANTITY DESC =====");
        getProductsByQuantityDesc();

        System.out.println("\n===== PAGINATION : FIRST 3 PRODUCTS =====");
        getPaginatedProducts(0, 3);

        System.out.println("\n===== PAGINATION : NEXT 3 PRODUCTS =====");
        getPaginatedProducts(3, 3);

        System.out.println("\n===== AGGREGATE OPERATIONS =====");
        aggregateOperations();

        System.out.println("\n===== GROUP BY DESCRIPTION =====");
        groupByDescription();

        System.out.println("\n===== PRODUCTS IN PRICE RANGE 100 TO 1000 =====");
        filterByPriceRange(100, 1000);

        System.out.println("\n===== LIKE QUERIES =====");
        likeQueries();

        HibernateUtil.getSessionFactory().close();
    }

    public static void insertProducts() 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        try 
        {
            Product p1 = new Product("Laptop", "Electronics", 55000, 10);
            Product p2 = new Product("Mouse", "Accessories", 500, 50);
            Product p3 = new Product("Keyboard", "Accessories", 1200, 30);
            Product p4 = new Product("Phone", "Electronics", 25000, 15);
            Product p5 = new Product("Notebook", "Stationery", 100, 100);
            Product p6 = new Product("Pen", "Stationery", 20, 200);
            Product p7 = new Product("Headphones", "Electronics", 2000, 25);
            Product p8 = new Product("Chair", "Furniture", 3500, 5);

            session.persist(p1);
            session.persist(p2);
            session.persist(p3);
            session.persist(p4);
            session.persist(p5);
            session.persist(p6);
            session.persist(p7);
            session.persist(p8);

            tx.commit();
            System.out.println("Products inserted successfully.");
        } 
        catch (Exception e) 
        {
            tx.rollback();
            e.printStackTrace();
        } 
        finally 
        {
            session.close();
        }
    }

    public static void getProductsByPriceAsc() 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        String hql = "from Product p order by p.price asc";
        List<Product> products = session.createQuery(hql, Product.class).list();

        for (Product p : products) 
        {
            printProduct(p);
        }

        session.close();
    }

    public static void getProductsByPriceDesc() 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        String hql = "from Product p order by p.price desc";
        List<Product> products = session.createQuery(hql, Product.class).list();

        for (Product p : products) 
        {
            printProduct(p);
        }

        session.close();
    }

    public static void getProductsByQuantityDesc() 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        String hql = "from Product p order by p.quantity desc";
        List<Product> products = session.createQuery(hql, Product.class).list();

        for (Product p : products) 
        {
            printProduct(p);
        }

        session.close();
    }

    public static void getPaginatedProducts(int start, int count) 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        String hql = "from Product p order by p.id";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setFirstResult(start);
        query.setMaxResults(count);

        List<Product> products = query.list();

        for (Product p : products) 
        {
            printProduct(p);
        }

        session.close();
    }

    public static void aggregateOperations() 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        Long totalCount = session.createQuery(
                "select count(p) from Product p", Long.class).uniqueResult();
        System.out.println("Total products = " + totalCount);

        Long availableCount = session.createQuery(
                "select count(p) from Product p where p.quantity > 0", Long.class).uniqueResult();
        System.out.println("Products where quantity > 0 = " + availableCount);

        List<Object[]> groupedCount = session.createQuery(
                "select p.description, count(p) from Product p group by p.description",
                Object[].class).list();

        System.out.println("Count grouped by description:");
        for (Object[] row : groupedCount) 
        {
            System.out.println(row[0] + " -> " + row[1]);
        }

        Object[] minMax = session.createQuery(
                "select min(p.price), max(p.price) from Product p", Object[].class).uniqueResult();

        System.out.println("Minimum price = " + minMax[0]);
        System.out.println("Maximum price = " + minMax[1]);

        session.close();
    }

    public static void groupByDescription() 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        String hql = "select p.description, count(p) from Product p group by p.description";
        List<Object[]> result = session.createQuery(hql, Object[].class).list();

        for (Object[] row : result) 
        {
            System.out.println("Description: " + row[0] + ", Count: " + row[1]);
        }

        session.close();
    }

    public static void filterByPriceRange(double min, double max) 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        String hql = "from Product p where p.price between :minPrice and :maxPrice";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("minPrice", min);
        query.setParameter("maxPrice", max);

        List<Product> products = query.list();

        for (Product p : products) 
        {
            printProduct(p);
        }

        session.close();
    }

    public static void likeQueries() 
    {
        Session session = HibernateUtil.getSessionFactory().openSession();

        System.out.println("\nNames starting with 'P':");
        List<Product> startList = session.createQuery(
                "from Product p where p.name like 'P%'", Product.class).list();
        for (Product p : startList) 
        {
            printProduct(p);
        }

        System.out.println("\nNames ending with 'e':");
        List<Product> endList = session.createQuery(
                "from Product p where p.name like '%e'", Product.class).list();
        for (Product p : endList) 
        {
            printProduct(p);
        }

        System.out.println("\nNames containing 'top':");
        List<Product> containList = session.createQuery(
                "from Product p where p.name like '%top%'", Product.class).list();
        for (Product p : containList) 
        {
            printProduct(p);
        }

        System.out.println("\nNames with exact 5 characters:");
        List<Product> lengthList = session.createQuery(
                "from Product p where p.name like '_____'", Product.class).list();
        for (Product p : lengthList) 
        {
            printProduct(p);
        }

        session.close();
    }

    public static void printProduct(Product p) 
    {
        System.out.println(
                "ID: " + p.getId() +
                ", Name: " + p.getName() +
                ", Description: " + p.getDescription() +
                ", Price: " + p.getPrice() +
                ", Quantity: " + p.getQuantity()
        );
    }
}