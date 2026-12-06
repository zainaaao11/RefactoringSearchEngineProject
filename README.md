# SearchEngine

### Landing HomePage
![HomePage](https://github.com/marwankefah/SearchEngine/blob/master/homePage.PNG)
### Sample Image Search
![ImageSearch](https://github.com/marwankefah/SearchEngine/blob/master/ImageSearch.PNG)
# Table of Contents

Objectives

Search Engine Modules

Web Crawler

Indexer

Query ProcessorRanker

Web Interface Additional Features

# Objectives

The aim of this project is to develop a simple Crawler- based search engine that demonstrates the main features of a search engine (web crawling, indexing and ranking) and the interaction between them.

# Search Engine Modules

## Web Crawler

The web crawler is a software agent that collects documents from the web. The crawler starts with a list of URL addresses (seed set). It downloads the documents identified by these URLs and extracts hyper-links from them. The extracted URLs are added to the list of URLs to be downloaded. Thus, web crawling is a recursive process.

## Indexer

The output of web crawling process is a set of downloaded HTML documents. To respond to user queries fast enough, the contents of these documents have to be indexed in a data structure that stores the words contained in each document and their importance .

## Query Processor

This module receives search queries, performs necessary preprocessing and searches the index for relevant documents. Retrieve documents containing words that share the same stem with those in the search query. For example, the search query &quot;travel&quot; should match (with lower degree) the words &quot;traveler&quot;, &quot;traveling&quot; … etc.

## Ranker

The ranker module sorts documents based on their popularity and relevance to the search query.

#### Relevance:

Relevance is a relation between the query words and the result page and could be calculated in several

ways such as tf-idf of the query word in the result page or simply whether the query word appeared in the title, heading, or body. And then you aggregate the scores from all query words to produce the final page relevancescore.


#### Popularity:

Popularity is a measure for the importance of any web page regardless the requested query

## Web Interface

- This interface receives user queries and displays the resulting pages returned by theengine
- The result appears with **snippets** of the text containing queries words. The output should looklike google/bing&#39;s resultspage

- Pagination of results (i.e. if you got 200 results, they should appear on 20 pages, each page with10

results)

- suggestion mechanism that stores queries submitted by all users. As the user types a newquery, your web application should suggest popular completions to that query using some interactive mechanism such asAJAX.
- Thewebinterfaceshoulddisplaysuggestionswhiletheuseristypingtheirsearchquery.Forexample, if the user typed &#39;World&#39;, then a list of suggestions should be displayed **&#39;World Cup&#39;** , **&#39;World Health Organization&#39;** , **&#39;World War&#39;** , **&#39;World Meter&#39;** , ..etc.

# Additional Features

### ImageSearch:

The user can search the web for **images** on a given search query. For example, if the user used this feature and searched for &quot;World Cup&quot;, then the ranker should return the most relevant images to this query.


### RelevanceScore:

Your relevance score has to include the following aside from **word similarity** :

- **Geographic location of the user:** increasing the score of web pages related to the user&#39;s location. A web page(s) can be related to certain location(s) in many ways (server location, company&#39;s location, visitors&#39; location, URL extension, etc). It will be sufficient to consider one of these ways to score the geographic relevance of web page. For example, a web page having the .uk extension is more relevant to users in UK, a web page having the .cn extension is more relevant to users in China, and soon.

- **How recent is the web page?** A web page&#39;s score increases because it was published recently. Itshouldbenotedthatsomewebsitesdonotmentionthewebpage&#39;screationdateintheHTML.


### Trends:

Your query processor should keep track of search trends. We need to view the trends about the **most**** searched persons**in each country.

### Voice RecognitionSearch:

The voice endpoint is a placeholder and currently returns an empty response.

## Optional MySQL suggestions

SearchEngine uses MongoDB by default. You can opt in to MySQL 8 for recording queries and looking up autocomplete suggestions. Search results, the search index, and trends continue to use MongoDB.

1. Create a MySQL database such as `searchengine` and run [db/mysql-suggestions.sql](db/mysql-suggestions.sql) in it. Give the application account `SELECT` and `INSERT` access to `search_suggestions`.
2. Put a compatible MySQL Connector/J JAR in Tomcat's `lib` directory. Connector/J 9.5.0 was tested with Java 11 and MySQL 8.0. [Tomcat JNDI setup](https://tomcat.apache.org/tomcat-9.0-doc/jndi-datasource-examples-howto.html) · [Connector/J 9.5.0](https://dev.mysql.com/doc/relnotes/connector-j/en/news-9-5-0.html)
3. Add the following entries to the application's local Tomcat Context, typically `$CATALINA_BASE/conf/Catalina/localhost/ROOT.xml` for a root deployment. Keep any existing Context settings and use your own database credentials.

```xml
<Context>
    <Parameter name="searchengine.suggestions.backend" value="mysql" override="false" />
    <Resource name="jdbc/SearchSuggestions"
              auth="Container"
              type="javax.sql.DataSource"
              driverClassName="com.mysql.cj.jdbc.Driver"
              url="jdbc:mysql://127.0.0.1:3306/searchengine"
              username="searchengine_app"
              password="YOUR_LOCAL_PASSWORD"
              maxTotal="8"
              maxIdle="4"
              maxWaitMillis="5000" />
</Context>
```

4. Restart Tomcat. Search for `astronomy` once, then open `/suggestion?input=TRONO` on the same server. The response should include `astronomy`.

The MySQL store keeps one row per query text and returns case-insensitive matches in insertion order. Its regular expressions are evaluated by MySQL, so specialized patterns can differ from MongoDB. Each store has its own suggestion history. [MySQL regular expressions](https://dev.mysql.com/doc/refman/8.0/en/regexp.html)

Remove the `searchengine.suggestions.backend` parameter or set it to `mongodb` to use MongoDB suggestions again.

## Project diagrams and API

- [PlantUML class diagram](docs/uml/searchengine-class.puml) shows the search strategies, ranking logic, persistence, and indexing classes.
- [PlantUML use-case diagram](docs/uml/searchengine-use-cases.puml) shows what search users and project operators can do.
- [HTTP API](docs/api.md) describes the existing endpoints and their request and response fields.

Open the `.puml` files in IntelliJ with PlantUML support enabled to preview them. You can also render them from the command line with [PlantUML](https://plantuml.com/command-line).

## Build, tests, and coverage

On a fresh Maven installation, register the Jaunt JAR included in the repository before the first build. Run these commands from the repository root with Java 11.

~~~sh
mvn -B -ntp org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file -Dfile=src/main/resources/jaunt1.6.0.jar -DgroupId=com.jaunt -DartifactId=jaunt -Dversion=1.6.0 -Dpackaging=jar
mvn -B -ntp clean verify
~~~

This builds `target/ROOT.war` and generates test results in `target/surefire-reports/` and the JaCoCo report at `target/site/jacoco/index.html`. The coverage report measures the application package `com.apt`. GitHub Actions runs the Java 11 build on pushes and pull requests and publishes the test and coverage reports.

## Run locally on Windows

1. Start your local MongoDB instance. SearchEngine uses the `dex` database on the default local MongoDB connection when `SEARCHENGINE_MONGO_URI` is unset.
2. Build `target/ROOT.war` with the Maven commands above. Deploy it as the root application in your Tomcat 9 instance by placing it in that instance's `webapps` directory.
3. Start Tomcat with Java 11. In PowerShell, run the following from the repository root so the app can find `stopwords_en.txt`. Replace the example path with your Tomcat installation.

   ~~~powershell
   $env:CATALINA_HOME = 'C:\path\to\apache-tomcat-9'
   & "$env:CATALINA_HOME\bin\catalina.bat" run
   ~~~

4. Open [SearchEngine](http://localhost:8080/). To check the local demo, search for `astronomy`. It returns **Astronomy demo** when that page is already indexed in your MongoDB database.

## Run with Docker Compose

Start Docker with Linux containers and run the following from the repository root.

~~~sh
docker compose up --build -d
~~~

Open [SearchEngine](http://localhost:8080/) once Tomcat is ready. Compose starts the application and MongoDB, stores MongoDB data in a named volume, and connects the application using `SEARCHENGINE_MONGO_URI`. The application still uses the driver's default MongoDB connection when that variable is unset.

On first startup, the Compose database has no indexed content. Search results appear after you populate its `dex` database. The app is published on local port 8080, so stop any other service using that port before starting this stack.

Use `docker compose down` to stop the stack and keep its database volume.

