package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BlogPost
import com.example.ui.AppViewModel
import com.example.ui.CareerOpening
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToProducts: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val blogs by viewModel.blogs.collectAsState()

    var showApplyDialog by remember { mutableStateOf<CareerOpening?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // 1. HERO BANNER CAROUSEL
            HeroBannerSection(onNavigateToServices, onNavigateToAi)

            Spacer(modifier = Modifier.height(16.dp))

            // 2. BRAND LOGOS SLIDER
            BrandLogosSection()

            Spacer(modifier = Modifier.height(24.dp))

            // 3. WHY CHOOSE US
            WhyChooseUsSection()

            Spacer(modifier = Modifier.height(24.dp))

            // 4. BRIEF SERVICES HIGHLIGHT
            QuickServicesHighlight(onNavigateToServices, onNavigateToProducts)

            Spacer(modifier = Modifier.height(24.dp))

            // 5. CORPORATE SOLUTIONS SECTION
            CorporateSolutionsSection()

            Spacer(modifier = Modifier.height(24.dp))

            // 6. LATEST REPAIR BLOGS
            LatestBlogsSection(blogs)

            Spacer(modifier = Modifier.height(24.dp))

            // 7. FREQUENTLY ASKED QUESTIONS
            FaqSection()

            Spacer(modifier = Modifier.height(24.dp))

            // 8. CAREERS CORNER
            CareersSection(viewModel.careerOpenings) { opening ->
                showApplyDialog = opening
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 9. REVIEWS & CUSTOMER FEEDBACK
            ReviewsSection()

            Spacer(modifier = Modifier.height(24.dp))

            // 10. CONTACT INFO & ACCESSIBLE CTA
            ContactInfoSection()

            Spacer(modifier = Modifier.height(80.dp)) // padding for floating buttons/nav
        }

        // WhatsApp Floating CTA Button (Standard in IT repair websites for quick bookings)
        val context = LocalContext.current
        FloatingActionButton(
            onClick = {
                // Instantly open WhatsApp or trigger dialog/link in real scenario
            },
            containerColor = Color(0xFF25D366), // WhatsApp Green
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 80.dp)
                .testTag("whatsapp_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Chat,
                contentDescription = "Contact WhatsApp support"
            )
        }
    }

    // Careers Modal Form
    if (showApplyDialog != null) {
        CareerApplyDialog(
            opening = showApplyDialog!!,
            onDismiss = { showApplyDialog = null },
            onSubmit = { name, exp, notes ->
                viewModel.submitJobApplication(showApplyDialog!!.title, name, exp, notes)
                showApplyDialog = null
            }
        )
    }
}

@Composable
fun HeroBannerSection(onNavigateToServices: () -> Unit, onNavigateToAi: () -> Unit) {
    val banners = listOf(
        BannerSlide(
            title = "Precision Chip & Logic Board Repair",
            subtitle = "Apple MacBooks and High-End Gaming PC Micro-soldering Diagnostics. Quick, fully warrantied turnaround.",
            actionText = "Book Repair",
            color = MaterialTheme.colorScheme.primary,
            tagline = "Solder Expert Level"
        ),
        BannerSlide(
            title = "Hardware Fault? Ask Our AI Diagnostician!",
            subtitle = "Describe motherboard beeps or system screen flickers and get verified engineering guidance immediately.",
            actionText = "Identify Defect",
            color = MaterialTheme.colorScheme.tertiary,
            tagline = "Powered by Gemini 3.5"
        ),
        BannerSlide(
            title = "Enterprise IT SLA Contracts",
            subtitle = "Corporate Asset Management, AMC maintenance schedules, and lightning onsite support for offices.",
            actionText = "Partner Solutions",
            color = MaterialTheme.colorScheme.surfaceVariant,
            tagline = "Zero Downtime SLA"
        )
    )

    var currentIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(6000)
            currentIdx = (currentIdx + 1) % banners.size
        }
    }

    val active = banners[currentIdx]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .padding(16.dp)
            .testTag("hero_banner"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            active.color.copy(alpha = 0.15f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.CenterStart),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = active.tagline.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = active.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = active.subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            if (currentIdx == 1) onNavigateToAi() else onNavigateToServices()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = active.color)
                    ) {
                        Text(active.actionText, fontSize = 13.sp)
                    }
                    
                    // Small indicators
                    Row(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        banners.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == currentIdx) 10.dp else 6.dp)
                                    .background(
                                        color = if (idx == currentIdx) active.color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

data class BannerSlide(
    val title: String,
    val subtitle: String,
    val actionText: String,
    val color: Color,
    val tagline: String
)

@Composable
fun BrandLogosSection() {
    val brands = listOf(
        BrandLogo("Apple", Icons.Default.LaptopMac),
        BrandLogo("Dell", Icons.Default.Computer),
        BrandLogo("HP", Icons.Default.Laptop),
        BrandLogo("Lenovo", Icons.Default.DesktopMac),
        BrandLogo("ASUS", Icons.Default.DeveloperMode),
        BrandLogo("Acer", Icons.Default.Widgets)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "AUTHORIZED REPAIR BROKERS FOR MAJOR BRANDS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            letterSpacing = 1.sp
        )
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(brands) { brand ->
                Card(
                    modifier = Modifier.width(115.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = brand.icon,
                            contentDescription = brand.name,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = brand.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

data class BrandLogo(val name: String, val icon: ImageVector)

@Composable
fun WhyChooseUsSection() {
    val benefits = listOf(
        BenefitCard(Icons.Default.Verified, "No Fix, No Fee", "If we can't repair your system's motherboard, you pay absolutely nothing."),
        BenefitCard(Icons.Default.Speed, "Same-Day Spares", "Batteries, chargers, and RAM modules swapped on-site in under 2 hours."),
        BenefitCard(Icons.Default.Shield, "90-Day Warranty", "Every logic-board soldered and screen replaced is backed by full warranty coverage."),
        BenefitCard(Icons.Default.Psychology, "AI Diagnostic Desk", "Armed with customized expert machine learning models to identify errors.")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Why Choose SKB Computer?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "A decades-long legacy of trust, pristine hardware execution, and tech proficiency.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        benefits.forEach { benefit ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = benefit.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = benefit.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = benefit.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

data class BenefitCard(val icon: ImageVector, val title: String, val description: String)

@Composable
fun QuickServicesHighlight(onNavigateToServices: () -> Unit, onNavigateToProducts: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Repair Services & Dynamic Buybacks",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Submit a diagnostic ticket, trace its progress with automated notifications, or request an instant trade-in cash valuation for your old devices.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onNavigateToServices,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Repair & Buybacks", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onNavigateToProducts,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                ) {
                    Text("Browse Spares Store", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun CorporateSolutionsSection() {
    val items = listOf(
        "Annual Maintenance Contracts (AMC)",
        "Bulk Office Computer Procurements",
        "Secure IT Asset Liquidations & Disposal",
        "Networking Infrastructure & Switch Deployments"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Corporate IT Managed Solutions",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            items.forEach { bullet ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = bullet, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }
            }
        }
    }
}

@Composable
fun LatestBlogsSection(blogs: List<BlogPost>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Latest Repair Guides & Tech Articles",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Expand your technical self-diagnosis knowledge.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(blogs) { post ->
                Card(
                    modifier = Modifier.width(260.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = post.category,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(text = post.readTime, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = post.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = post.content,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "By ${post.author}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FaqSection() {
    val faqs = listOf(
        FaqItem("What if you diagnose a fault, but it's too expensive to repair?", "We follow a strict 'No Fix, No Fee' pricing ethic. If you decide to waive repair after a diagnosis because of component costs, you pay zero diagnostics or platform fee, and we schedule return of your device."),
        FaqItem("How do your Annual Maintenance Contracts (AMC) work?", "Our corporate AMC covers routine thermal checks, software audits, system cleaning, patch updates, networking safety controls, and unlimited SLA remote responses. We offer customized standard packages for retail counters up to high-density server nodes."),
        FaqItem("How is the Buyback trade-in quote calculated?", "Our systems dynamically assess the market depreciation of components, factoring in condition levels ('Excellent', 'Good', 'Fair', 'Faulty'). Fully hardware-verified quotes are delivered instantly, following which a pickup runner brings your cash payment."),
        FaqItem("Are replacement screens and laptop batteries authentic?", "We swap and source high-quality OEM replacements that are certified of standard capacitance levels, matching your exact product serial markers. They are covered under our stress warranty clauses.")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Frequently Asked Questions",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Quick answers to help you navigate IT repairs, warranty cycles & payments.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        faqs.forEach { faq ->
            var expanded by remember { mutableStateOf(false) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = faq.question,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand answer",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (expanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = faq.answer,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

data class FaqItem(val question: String, val answer: String)

@Composable
fun CareersSection(openings: List<CareerOpening>, onApply: (CareerOpening) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Careers at SKB Computer",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Join our state-of-the-art diagnostic repair lab.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        openings.forEach { job ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = job.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = job.type,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = job.location,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = job.requirements,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onApply(job) },
                        modifier = Modifier.align(Alignment.End),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Apply Online", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewsSection() {
    val reviews = listOf(
        Review("Nikhil Sethi", "My ASUS ROG kept overheating and shutting down while rendering code. SKB diagnosed dried thermal paste, repasted it with noctua compounds, and cleaned dust logs. Working pristine now!", 5.0),
        Review("Radhika Iyer", "Corporate procurement was extremely straightforward. Ordered 12 pre-tested Dell desktop installations and scheduled weekly AMC router maintenance checks. Highly recommended customer service.", 5.0)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "What Our Customers Say",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Real testimonials and review ratings from satisfied IT clients.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reviews) { r ->
                Card(
                    modifier = Modifier.width(280.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = r.userName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            repeat(r.rating.toInt()) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${r.text}\"",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 16.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

data class Review(val userName: String, val text: String, val rating: Double)

@Composable
fun ContactInfoSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "SKB Computer Tech HQ Location",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Shop No 14, Plot C, Cannaught Place Inner Lane-B, New Delhi, India 110001",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "+91 98765-43210  /  +91 99999-88888",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "support@skbcomputer.com / sales@skbcomputer.com",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerApplyDialog(
    opening: CareerOpening,
    onDismiss: () -> Unit,
    onSubmit: (name: String, exp: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Apply: ${opening.title}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Submitting application file as profile. Enter your contact parameters and brief experience summaries.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth().testTag("career_name_input")
                )

                OutlinedTextField(
                    value = experience,
                    onValueChange = { experience = it },
                    label = { Text("Years of Relevant Work Exp") },
                    placeholder = { Text("e.g. 4 years") },
                    modifier = Modifier.fillMaxWidth().testTag("career_exp_input")
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Brief Tech Cover Notes") },
                    placeholder = { Text("What soldering or chipset replacement skills do you possess?") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("career_notes_input"),
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSubmit(name, experience, notes)
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("career_submit_button")
            ) {
                Text("Submit Resume Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
