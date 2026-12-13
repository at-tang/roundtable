<img src='common_assets/roundtable_banner_2.png'/>


<h1>Roundtable - AI-Powered Collaborative Learning Platform</h1>
</hr>
<p>A prototype full-stack web application designed for university students to connect and collaborate with one another in their learning, providing a shared platform for students to discuss course content, share written lecture notes, and support each other in their endeavours.</p>
<p><b>Tech Stack: </b> JavaScript/TypeScript, React, Next.js, Java, Spring Boot, SQL, PostgreSQL, AWS (EC2, S3, RDS)

<p><b>Libraries/Tools Used:</b> TipTap, NextAuth (OAuth 2.0), Spring Security, WebSockets, EmbedPDF, Spring AI, Ollama


<h2>Features</h2>
<p>A brief roadmap of the intended features that will be implemented within the application.
<ul>
    <li>Cloud-based storage via AWS S3 and RDS (PostgreSQL)
    <li>Third-party Authentication with Google Sign-in (Complete Nov 30)
    <li>Security features such as Spring Security, JWT, authentication (Complete Nov 30)
    <li>Built in Rich Text Editor (Completed December 2)
    <li>Real-time Messaging System (Complete December 3)
    <li>Built-in PDF Viewer with AI integration to answer queries, create quizzes based on material (Completed December 12)
    <li>Sleek, detailed UI to provide a comfortable experience
</ul>


<h2>Screenshots</h2>

<img src='common_assets/roundtable_sample_screenshot_1.jpg'/>

<h2>Secondary Features</h2>
<p>Planned features that will likely be added after the core functionality is complete
<ul>
<li>The ability to save specific resources (2)
<li>Calendar system to plan events and get togethers (1)
<li>Automatic emails to specific channels (3)
<li>Notification system (4)
</ul>


<h2>History</h2>

<p><b>November 23-25, 2026</b>
<ul>
<li>Completed planning for the project
<li>Finished all the custom assets
<li>Began work on the codebase, implementing S3 functionality
<li>Added User class
</ul>

<p><b>November 26, 2026</b>
<ul>
<li>Implemented the basic schemas within the database
<li>Began mapping out the specific service functions
<li>Implemented most Group-related functions
</ul>

<p><b>November 27, 2026</b>
<ul>
<li><b>Time Spent: </b> 4 hours (free day)
<li>Added the backend functionality for rating folders
<li>Implemented most of the Folder and Resource API functions
</ul>

<p><b>November 28-29, 2026</b>
<ul>
<li>Completed most Message / Channel API functions
<li>Implemented a basic API call function and added frontend equivalents to all folder 
</ul>

<p><b>November 30, 2026</b>
<ul>
<li>Implemented the remaining API functions into the frontend
<li>Began work on header, basic components, and the login page
</ul>

<p><b>December 1, 2026</b>
<ul>
<li>Implemented a built-in Rich Text editor
<li>Completed the homepage
</ul>

<p><b>December 2, 2026</b>
<ul>
<li>Implemented the homepage for each specific group
<li>Popup to create a new channel
</ul>

<p><b>December 3, 2026</b>
<p>I had an entire free day to work on the project, so I challenged myself to complete the fundamental features of the chat aspect of the project
<ul>
<li>Major corrections to the backend regarding Channels, Messages
<li>Large backend configurations in Security, and WebSocketConfig
<li>Configured WebSockets/STOMP for realtime message updates
<li>Basic work on the frontend aspect of the message system
</ul>

<p><b>December 4-5, 2026</b>
<ul>
<li>Fully implemented the frontend sidebar for navigation
</ul>

<p><b>December 6-8, 2026</b>
<ul>
<li>Due to exam season, progress on the project will become slightly less rapid.
<li>Added functionality for users to upload files to folders
<li>Implemented a page to view PDFs and images uploaded to the site, which retrieves the data from AWS S3
</ul>

<p><b>December 9, 2026</b>
<ul>
<li>Found time to begin implementing AI features today
<li>Integrated vector embeddings that activate when the user asks questions about an attached PDf document, mainly for speed and efficiency
</ul>

<p><b>December 10, 2026</b>
<ul>
<li>Developed two backend AI-related functions to ask queries about resources/folders and generate quizzes based on content
</ul>

<p><b>December 11, 2026</b>
<ul>
<li>Mainly focused on connecting the bridges between the many islands of features I have developed.
<li>Implemented user settings to change username and profile picture
<li>Added Join/Leave buttons for groups
</ul>


