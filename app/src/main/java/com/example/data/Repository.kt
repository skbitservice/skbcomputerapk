package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SkbRepository(
    private val productDao: ProductDao,
    private val repairTicketDao: RepairTicketDao,
    private val buybackDao: BuybackDao,
    private val blogPostDao: BlogPostDao
) {
    val products: Flow<List<Product>> = productDao.getAllProducts()
    val tickets: Flow<List<RepairTicket>> = repairTicketDao.getAllTickets()
    val buybacks: Flow<List<BuybackRequest>> = buybackDao.getAllBuybacks()
    val blogs: Flow<List<BlogPost>> = blogPostDao.getAllBlogs()

    suspend fun insertProduct(product: Product) = productDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)

    suspend fun insertTicket(ticket: RepairTicket) = repairTicketDao.insertTicket(ticket)
    suspend fun updateTicket(ticket: RepairTicket) = repairTicketDao.updateTicket(ticket)
    suspend fun deleteTicketById(id: Int) = repairTicketDao.deleteTicketById(id)

    suspend fun insertBuyback(request: BuybackRequest) = buybackDao.insertBuyback(request)
    suspend fun updateBuyback(request: BuybackRequest) = buybackDao.updateBuyback(request)

    suspend fun insertBlog(post: BlogPost) = blogPostDao.insertBlog(post)
    suspend fun deleteBlog(post: BlogPost) = blogPostDao.deleteBlog(post)

    suspend fun seedInitialData() {
        // Seeding Products if empty
        val currentProducts = products.first()
        if (currentProducts.isEmpty()) {
            val seedProducts = listOf(
                Product(
                    name = "MacBook Air M2",
                    category = "Laptop",
                    brand = "Apple",
                    price = 99900.0,
                    specs = "8-Core CPU, 8-Core GPU, 8GB RAM, 256GB SSD, 13.6\" Liquid Retina Display",
                    description = "Supercharged by the next-generation M2 chip, the redesigned MacBook Air combines incredible performance and up to 18 hours of battery life into an ultra-thin aluminum enclosure.",
                    stockStatus = "In Stock",
                    imageRes = "ic_laptop_apple",
                    isFeatured = true
                ),
                Product(
                    name = "HP Pavilion x360",
                    category = "Laptop",
                    brand = "HP",
                    price = 65499.0,
                    specs = "Intel Core i5 12th Gen, 16GB DDR4 RAM, 512GB NVMe SSD, 14\" FHD Touch Screen, Windows 11",
                    description = "With a 360-degree hinge, you can adjust the laptop to any angle that suits your work. Touch-enabled FHD display makes design and web browsing ultra-intuitive.",
                    stockStatus = "In Stock",
                    imageRes = "ic_laptop",
                    isFeatured = true
                ),
                Product(
                    name = "Dell XPS 13 Plus",
                    category = "Laptop",
                    brand = "Dell",
                    price = 145000.0,
                    specs = "Intel Core i7 13th Gen, 16GB LPDDR5 RAM, 1TB NVMe SSD, 13.4\" UHD+ OLED Display",
                    description = "Our most powerful 13-inch laptop is twice as powerful as before in the same size. Crafted with CNC machined aluminum and glass for a premium minimalist aesthetic.",
                    stockStatus = "Low Stock",
                    imageRes = "ic_laptop_dell",
                    isFeatured = true
                ),
                Product(
                    name = "Lenovo ThinkPad T14",
                    category = "Laptop",
                    brand = "Lenovo",
                    price = 84900.0,
                    specs = "AMD Ryzen 7 PRO, 16GB RAM, 512GB SSD, 14\" IPS WUXGA Anti-glare Screen",
                    description = "The gold standard for business computing. Renowned for its signature keyboard comfortable tactile feed, high security features, and rugged spill-resistant design.",
                    stockStatus = "In Stock",
                    imageRes = "ic_laptop_lenovo",
                    isFeatured = false
                ),
                Product(
                    name = "ASUS ROG Zephyrus G14",
                    category = "Laptop",
                    brand = "ASUS",
                    price = 129990.0,
                    specs = "AMD Ryzen 9, NVIDIA RTX 4060 8GB, 16GB DDR5, 1TB SSD, 120Hz ROG Nebula QHD",
                    description = "Dynamic gaming powerhouse compacted in an ultra-portable 14\" form factor with AniMe Matrix LED lid indicators and advanced vapor chamber cooling.",
                    stockStatus = "In Stock",
                    imageRes = "ic_laptop_asus",
                    isFeatured = true
                ),
                Product(
                    name = "Acer Aspire 5 Slim",
                    category = "Laptop",
                    brand = "Acer",
                    price = 37990.0,
                    specs = "AMD Ryzen 5, 8GB DDR4 RAM, 512GB SSD, 15.6\" FHD IPS Panel, Radeon Graphics",
                    description = "Exceptional performance met with budget affordability. Perfect for college tasks, remote learning, media streaming, and everyday multitasking.",
                    stockStatus = "In Stock",
                    imageRes = "ic_laptop_acer",
                    isFeatured = false
                ),
                Product(
                    name = "SKB Streamer Station PC",
                    category = "Desktop",
                    brand = "Generics",
                    price = 87900.0,
                    specs = "Intel Core i7 13700K, Liquid Cooler, RTX 3060 Ti 8GB, 32GB RAM, 1TB NVMe Gen4 SSD",
                    description = "Custom-assembled by SKB experts with pristine cable routing and fully synchronized remote-controlled ARGB aesthetics. Ideal for intensive streaming and content creation.",
                    stockStatus = "In Stock",
                    imageRes = "ic_desktop",
                    isFeatured = true
                ),
                Product(
                    name = "Samsung 980 Pro SSD 1TB",
                    category = "Spare Part",
                    brand = "Generics",
                    price = 8499.0,
                    specs = "PCIe Gen 4.0 NVMe M.2 2280, Seq Reads up to 7000MB/s, Advanced heat Spreader",
                    description = "Unleash extreme bandwidth. Powered by a custom in-house controller designed to harmonize flash memory components for unparalleled responsiveness.",
                    stockStatus = "In Stock",
                    imageRes = "ic_spare_part",
                    isFeatured = false
                ),
                Product(
                    name = "Corsair Vengeance 16GB DDR4",
                    category = "Spare Part",
                    brand = "Generics",
                    price = 3800.0,
                    specs = "16GB (1x16GB) DDR4 3200MHz CL16, Aluminum Heatsink, Profiles support Intel XMP 2.0",
                    description = "Precision-screened ICs for overclocking safety on high-performance gaming motherboards.",
                    stockStatus = "In Stock",
                    imageRes = "ic_spare_part",
                    isFeatured = false
                ),
                Product(
                    name = "Keychron K2 Mechanical Keyboard",
                    category = "Accessory",
                    brand = "Generics",
                    price = 7200.0,
                    specs = "75% Wireless Layout, Gateron G-Pro Brown Switches, Hot-Swapping support, Backlit Keycap",
                    description = "Perfect tactile mechanical typing experience tailored seamlessly for both Mac and Windows layouts. Connects up to 3 devices fluidly.",
                    stockStatus = "In Stock",
                    imageRes = "ic_accessory",
                    isFeatured = true
                ),
                Product(
                    name = "Logitech MX Master 3S Mouse",
                    category = "Accessory",
                    brand = "Generics",
                    price = 9995.0,
                    specs = "8000 DPI Darkfield Sensor, MagSpeed Scrollwheel, Quiet Clicks, Flow-control",
                    description = "An ergonomic icon remastered. Enjoy quiet tactile clicks and track anywhere, even on glass, with a revolutionary high-precision scroll mechanism.",
                    stockStatus = "In Stock",
                    imageRes = "ic_accessory",
                    isFeatured = true
                )
            )
            for (p in seedProducts) {
                productDao.insertProduct(p)
            }
        }

        // Seeding Blog posts if empty
        val currentBlogs = blogs.first()
        if (currentBlogs.isEmpty()) {
            val seedBlogs = listOf(
                BlogPost(
                    title = "Understanding Computer POST Beep Codes",
                    category = "Repair Guides",
                    content = "When a computer fails to start but the hardware fans spin, the motherboard BIOS emits auditory beep codes. For standard AMI BIOS, 1 short beep represents a normal start. 3 short beeps indicates a memory failure—try reseating your RAM sticks. 5 short beeps warns of CPU malfunction. Understanding these can save you hundreds in diagnosis fees!",
                    author = "Amit Malhotra (Senior Repair Lead)",
                    readTime = "6 min read"
                ),
                BlogPost(
                    title = "Top 5 Upgrades for Slow Laptops in 2026",
                    category = "Buying Guides",
                    content = "Before tossing out your 4-year-old laptop, consider two key retrofits that deliver 90% of a new machine's speed at a fraction of the cost. First, swap mechanical HDDs for a crucial solid state SSD. Second, ensure you have at least 16GB of DDR4 memory. This allows web tools and modern multitasking to fly without bottling in virtual disk swap space.",
                    author = "Sanjay Kumar (Sales Consultant)",
                    readTime = "4 min read"
                ),
                BlogPost(
                    title = "Thermal Paste Maintenance Secrets",
                    category = "Repair Guides",
                    content = "If your laptop fan is screaming constantly and your keyboard feels incredibly hot, your CPU thermal compound has likely dried. Replacing thermal paste every 2 years keeps core temperatures down by 15°C, protects internal solder joints from heat degradation, and maximizes processor clock speeds during stressful software workloads.",
                    author = "Amit Malhotra (Senior Repair Lead)",
                    readTime = "5 min read"
                ),
                BlogPost(
                    title = "How AMC Contracts Benefit Business IT Lifecycle",
                    category = "Business IT Solutions",
                    content = "Annual Maintenance Contracts (AMCs) take the stress out of IT infrastructure. By partnering with SKB Computer for routine monthly cleanings, router diagnostics, server backups, and bulk software licensing, local businesses experience a 40% reduction in productivity-killing hardware downtime throughout the fiscal calendar.",
                    author = "Amit Malhotra (Senior Repair Lead)",
                    readTime = "7 min read"
                )
            )
            for (b in seedBlogs) {
                blogPostDao.insertBlog(b)
            }
        }
    }
}
