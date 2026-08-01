# Project Source Code

---

## 1. ProductShopApplication.java

```java
package com.sparktech.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProductShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductShopApplication.class, args);
    }

}
```

---

## 2. Product.java

```java
package com.sparktech.shop.products;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Product {
    @Id
    @NotNull(message = "ID is required")
    @Min(value = 1, message = "Id must be more than 1")
    @Max(value = 99, message = "Id must be less than 100")
    private Integer id;

    @NotBlank(message = "Name can't blank")
    @Size(min = 1, max = 100, message = "ID must be between 1-100")
    private String name;

    @NotEmpty(message = "Category is required")
    private String category;

    @NotNull(message = "Stock is required")
    @PositiveOrZero(message = "Stock can not be negative")
    private Integer stock;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.1", message = "Price must be more than 0")
    @DecimalMax(value = "999.99", message = "Price must be less than 1000")
    private Double price;

    private String status;
}
```

---

## 3. ProductController.java

```java
package com.sparktech.shop.products;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    // Add / Edit
    @GetMapping("/add")
    public String showForm(Model model) {
        model.addAttribute("name", "Mr. Java");
        model.addAttribute("product", new Product());
        return "form";
    }

    @PostMapping("/add")
    public String submit(@Valid @ModelAttribute Product product, BindingResult bindingResult) {
        log.info("Product {} has been submitted", product);

        if (bindingResult.hasErrors()) {
            return "form";
        }

        productService.saveProduct(product);
        log.info("Product {} has been saved", product);

        return "redirect:/product/add";
    }


    // List
    @GetMapping("list")
    public String list(Model model) {
        model.addAttribute("products", productService.getAll());
        return "list";
    }
}
```

---

## 4. ProductRepository.java (Interface)

```java
package com.sparktech.shop.products;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    // SELECT * FROM product WHERE stock > 10
    List<Product> findAllByStockGreaterThan(int stock);
    // SELECT * FROM product name = ? AND category = ?
    List<Product> findAllByNameEqualsIgnoreCaseAndCategoryEqualsIgnoreCase(String name, String category);
    void deleteAllByCategoryEqualsIgnoreCase(String category);
    long countAllByCategoryEqualsIgnoreCase(String category);
}
```

---

## 5. ProductService.java

```java
package com.sparktech.shop.products;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public void saveProduct(Product product) {
        if (product.getId() == 404) {
            System.out.println("Product not found");
            return;
        }

        productRepository.save(product);
    }

    public List<Product> getAll() {
        return productRepository.findAllByStockGreaterThan(10);
    }

    public Product getById(int id) {
        return productRepository.findById(id).orElse(null);
    }

    public void deleteById(int id) {
        productRepository.deleteById(id);
    }


}
```

---

## 6. Student.java

```java
package com.sparktech.shop.student;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "student_data")
public class Student {
    @Id
    private int id;
    private String name;
    @Column(name = "mygpa")
    private double gpa;

    @Embedded
    private Address address;

    @ElementCollection
    private List<String> mobileNumbers;

    @OneToOne
    private Guardian guardian;

    @ManyToOne
    private Department department;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Course> courses;
}
```

---

## 7. Guardian.java

```java
package com.sparktech.shop.student;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Guardian {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String email;
    private String mobile;
}
```

---

## 8. Department.java

```java
package com.sparktech.shop.student;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
}
```

---

## 9. Course.java

```java
package com.sparktech.shop.student;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String title;
    private double credits;

    @OneToMany
    private List<Student> students;
}
```

---

## 10. Address.java

```java
package com.sparktech.shop.student;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Address {
    @Column(name = "street_address")
    private String streetAddress;
    private String city;
    private String state;
    private String country;
}
```

---

## 11. ProductShopApplicationTests.java

```java
package com.sparktech.shop;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ProductShopApplicationTests {

    @Test
    void contextLoads() {
    }

}
```

---

## 12. form.html

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Product Form</title>
</head>
<body>

<h1 th:text="${name}"></h1>

<h1>Product Form</h1>
<form method="post" th:action="@{/product/add}" th:object="${product}">
    <label>Product ID</label><br>
    <input type="text" th:field="*{id}"><br>
    <span th:errors="*{id}" style="color: red"></span>
    <br><br>

    <label>Product Name</label><br>
    <input type="text" th:field="*{name}"><br>
    <span th:errors="*{name}" style="color: red"></span>
    <br><br>

    <label>Product Category</label><br>
    <input type="text" th:field="*{category}"><br>
    <span th:errors="*{category}" style="color: red"></span>
    <br><br>

    <label>Stock</label><br>
    <input type="number" th:field="*{stock}"><br>
    <span th:errors="*{stock}" style="color: red"></span>
    <br><br>

    <label>Price</label><br>
    <input type="number" th:field="*{price}"><br>
    <span th:errors="*{price}" style="color: red"></span>
    <br><br>

    <button type="submit">Add Product</button>
</form>

<br><br>

<a href="/product/list">Back to List</a>

</body>
</html>
```

---

## 13. list.html

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Product List</title>
</head>
<body>
    <h1>Product List</h1>

    <a href="/product/add">+ Add Product</a>
    <br><br>
    <p th:if="${products.isEmpty()}">No product available</p>
    <table border="1" th:unless="${products.isEmpty()}">
        <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Category</th>
            <th>Price</th>
            <th>Stock</th>
            <th>Action</th>
        </tr>
        <tr th:each="product : ${products}">
            <th th:text="${product.id}"></th>
            <th th:text="${product.name}"></th>
            <th th:text="${product.category}"></th>
            <th th:text="${product.price}"></th>
            <th th:text="${product.stock}"></th>
            <th><a th:href="@{'/product/edit/'+ ${product.id}}" style="padding-right: 10px">Edit</a><a href="#">Delete</a></th>
        </tr>
    </table>
</body>
</html>
```
