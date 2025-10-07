package com.example.prog7312part2ui

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.prog7312part2ui.models.Article
import com.example.prog7312part2ui.MarketPlaceActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NewsletterActivity : AppCompatActivity() {

    private lateinit var articleImage: ImageView
    private lateinit var articleTitle: TextView
    private lateinit var articleContent: TextView
    private lateinit var previousBtn: FrameLayout
    private lateinit var nextBtn: FrameLayout
    private lateinit var menuIcon: ImageView
    private lateinit var menuComponent: MenuComponent

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val articles = mutableListOf<Article>()
    private var currentArticleIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_newsletter)

        // Initialize views
        articleImage = findViewById(R.id.articleImage)
        articleTitle = findViewById(R.id.articleTitle)
        articleContent = findViewById(R.id.articleContent)
        previousBtn = findViewById(R.id.previousBtn)
        nextBtn = findViewById(R.id.nextBtn)
        menuIcon = findViewById(R.id.menuIcon)
        menuComponent = findViewById(R.id.menu_component)

        // Setup menu
        setupMenu()

        // Setup navbar
        setupNavbar()

        // Load articles from Firebase
        loadArticlesFromFirebase()

        // Previous button
        previousBtn.setOnClickListener {
            if (currentArticleIndex > 0) {
                currentArticleIndex--
                displayArticle(articles[currentArticleIndex])
            } else {
                Toast.makeText(this, "This is the first article", Toast.LENGTH_SHORT).show()
            }
        }

        // Next button
        nextBtn.setOnClickListener {
            if (currentArticleIndex < articles.size - 1) {
                currentArticleIndex++
                displayArticle(articles[currentArticleIndex])
            } else {
                Toast.makeText(this, "This is the last article", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupMenu() {
        // Menu icon click
        menuIcon.setOnClickListener {
            menuComponent.openMenu()
        }

        // Menu item clicks
        menuComponent.onMenuItemClickListener = { menuItem ->
            when (menuItem) {
                MenuComponent.MenuItem.PROFILE -> {
                    val intent = Intent(this,BioActivity::class.java)
                    startActivity(intent)
                }
                MenuComponent.MenuItem.BOOKSHOP_MARKET -> {
                    // Navigate to Calendar/Dashboard
                    startActivity(Intent(this, MarketPlaceActivity::class.java))
                }
                MenuComponent.MenuItem.CALENDAR -> {
                    // Navigate to Calendar/Dashboard
                    startActivity(Intent(this, DashboardActivity::class.java))
                }
                MenuComponent.MenuItem.CALCULATOR -> {
                    startActivity(Intent(this, CalculatorActivity::class.java))
                }
                MenuComponent.MenuItem.CLASSROOMS -> {
                    startActivity(Intent(this, ClassesActivity::class.java))
                }
                MenuComponent.MenuItem.STUDY_HALL -> {
                    // Navigate to Study Hall
                    Toast.makeText(this, "Study Hall coming soon", Toast.LENGTH_SHORT).show()
                }
                MenuComponent.MenuItem.STUDYHIVE_NEWS -> {
                    // Already on news page
                    Toast.makeText(this, "Study Hive News currently opened!", Toast.LENGTH_SHORT).show()
                }
                MenuComponent.MenuItem.SETTINGS -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                }
                MenuComponent.MenuItem.SIGN_OUT -> {
                    signOut()
                }
            }
        }
    }

    private fun setupNavbar() {
        // Tasks/Notes
        findViewById<FrameLayout>(R.id.nav_tasks).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        // Calendar/Dashboard
        findViewById<FrameLayout>(R.id.nav_calendar).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        // Marketplace
        findViewById<FrameLayout>(R.id.nav_calendar).setOnClickListener {
            startActivity(Intent(this, MarketPlaceActivity::class.java))
        }
    }

    private fun signOut() {
        auth.signOut()
        Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun loadArticlesFromFirebase() {
        db.collection("articles")
            .orderBy("order", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { documents ->
                articles.clear()
                for (document in documents) {
                    val article = document.toObject(Article::class.java)
                    articles.add(article)
                }

                if (articles.isNotEmpty()) {
                    displayArticle(articles[0])
                } else {
                    // No articles in Firebase, load defaults
                    loadDefaultArticles()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Error loading articles", Toast.LENGTH_SHORT).show()
                loadDefaultArticles()
            }
    }

    private fun loadDefaultArticles() {
        articles.clear()
        articles.addAll(listOf(
            Article(
                id = "1",
                title = "Finding Balance in Student Life",
                content = """University life can feel like a constant juggling act. Between assignments, lectures, part-time jobs, and the ever-present need to socialize, the key is learning how to create balance rather than burning out.

Something as simple as setting aside 20 minutes each day to review notes or break down a big project can prevent panic later. It's not about doing everything perfectly, but about staying engaged without sacrificing mental health.

At the same time, remember that rest isn't wasted time. Taking a break, going for a walk with a friend, having a simple meal, or even scrolling guilt-free for a while can recharge your batteries in ways that an endless study session can't.

Think of university not just as a place to earn a degree, but as a testing grounds for managing your time, energy, and productivity.

And don't forget—no one has it all figured out. If you're struggling, chances are the student sitting next to you is too. Reach out, share tips, swap notes, or just talk. Making connections is about academics and leaning on your peers can make navigating university less daunting and more fun.

Apps like StudyHive are designed to support this balance. By organizing your classes, tracking assignments, and keeping important dates visible, tools like these reduce mental clutter and help you focus on what actually matters—learning, growing, and enjoying the journey.

Remember: productivity isn't about doing more; it's about doing what matters, efficiently and sustainably. Use the tools available, lean on your support network, and give yourself permission to rest. That's how you thrive, not just survive, in student life.""",
                imageUrl = "https://fazeteen.com/cms/wp-content/uploads/2019/08/student-balance-11.jpg",
                order = 1
            ),
            Article(
                id = "2",
                title = "How AI is Transforming Student Success",
                content = """Artificial Intelligence is no longer a distant concept—it's actively reshaping how students learn, study, and achieve their goals. From personalized study recommendations to intelligent scheduling assistants, AI tools are becoming essential companions in the academic journey.

AI-powered apps can now analyze your study patterns, identify knowledge gaps, and suggest targeted resources to improve weak areas. Tools like StudyHive leverage these capabilities to help students organize their workload, predict busy periods, and allocate time more effectively.

The beauty of AI in education isn't about replacing human effort—it's about augmenting it. When an AI tutor breaks down a complex concept into digestible chunks, or when a smart flashcard app uses spaced repetition to optimize your memory retention, you're not cheating—you're learning smarter.

For time management, AI algorithms can predict how long assignments will take based on your past performance, warn you about conflicting deadlines, and even suggest optimal study times based on when you're most productive.

However, it's crucial to use AI as a tool, not a crutch. Over-reliance on AI for writing or problem-solving can hinder the development of critical thinking skills. The goal is to let AI handle the organizational heavy lifting so you can focus on deep learning and genuine understanding.

As AI continues to evolve, students who learn to harness these tools effectively will have a significant competitive advantage. The question isn't whether to use AI in your studies—it's how to use it wisely and ethically to maximize your potential.""",
                imageUrl = "https://fumbo.ai/wp-content/uploads/2022/03/r2g3vc3r-1024x659.png",
                order = 2
            ),
            Article(
                id = "3",
                title = "Mastering Time Management: Strategies That Work",
                content = """Time management isn't just about squeezing more tasks into your day—it's about making intentional choices that align with your goals and well-being. Here are evidence-based strategies that actually work for students.

The Pomodoro Technique remains one of the most effective methods: work in focused 25-minute intervals followed by 5-minute breaks. This prevents mental fatigue while maintaining concentration. After four "pomodoros," take a longer 15-30 minute break. Apps like StudyHive can help track these sessions.

Time blocking takes planning to the next level. Instead of maintaining a scattered to-do list, assign specific time slots to tasks in your calendar. This creates accountability and helps you visualize exactly how you're spending your hours.

The Eisenhower Matrix is invaluable for prioritization. Categorize tasks into four quadrants: urgent and important, important but not urgent, urgent but not important, and neither urgent nor important. Focus most of your energy on the "important but not urgent" quadrant—that's where real progress happens.

Learn to say no. Every commitment you make is time you can't spend elsewhere. Be selective about extracurriculars, social events, and additional responsibilities. It's better to do a few things well than many things poorly.

Build buffer time into your schedule. Tasks always take longer than expected. If you schedule activities back-to-back, one delay cascades into chaos. Leave breathing room between commitments.

Finally, conduct weekly reviews. Spend 15 minutes every Sunday assessing what worked, what didn't, and what needs to change. Time management is a skill that improves with deliberate practice and self-reflection.

Remember, the goal isn't perfection—it's sustainable progress toward your goals while maintaining your mental health and relationships.""",
                imageUrl = "https://media.licdn.com/dms/image/v2/D5612AQHrslrT14zEMg/article-cover_image-shrink_720_1280/article-cover_image-shrink_720_1280/0/1728643040573?e=2147483647&v=beta&t=rJqGnz-ZoxuqoKQeG_gx4Dq9BBz8cv5fjRaOqInPc5s",
                order = 3
            )
        ))

        if (articles.isNotEmpty()) {
            displayArticle(articles[0])
        }
    }

    private fun displayArticle(article: Article) {
        articleTitle.text = article.title
        articleContent.text = article.content


        if (article.imageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(article.imageUrl)
                .placeholder(R.drawable.logo_yellow_background)
                .error(R.drawable.logo_yellow_background)
                .into(articleImage)
        } else {
            articleImage.setImageResource(R.drawable.logo_yellow_background)
        }
    }
}