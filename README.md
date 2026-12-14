# Dining AI Assistant
An AI-powered dining assistant that helps travelers understand restaurant menus in countries where English is not the main language. Take a photo of a menu to translate dishes into English, understand likely ingredients and possible allergens, ask questions about the menu, and pay using PayPal Sandbox, all in one place.

## The problem
Traveling somewhere new is exciting, but ordering food can be difficult when the restaurant menu is in a language you do not understand. It can be hard to know what a dish contains, whether it may include an ingredient you need to avoid, or how much it costs. Travelers may also miss local specialties simply because they do not know what to look for.

## The solution
Dining AI Assistant brings several parts of the dining experience together. It helps users understand a foreign-language menu, explore dishes with AI, keep dietary preferences in mind, and complete a test payment through PayPal Sandbox.

## Screenshots

### Front page

![Front page](screenshots/frontpage.png)

### Example of a menu to translate

![Example of a menu to translate](screenshots/example%20of%20menu%20to%20be%20translated.png)

### Allergies and preferences

![Allergies and preferences](screenshots/allergies%20and%20preferences.png)

### Translated dishes

![Translated dishes](screenshots/translated%20dish.png)

### Ask the AI

![Ask the AI](screenshots/ask%20AI.png)

### PayPal Sandbox payment

![PayPal Sandbox payment](screenshots/payment.png)

### Receipt

![Receipt](screenshots/receipt.png)

### Receipt by email

![Receipt by email](screenshots/email%20receipt.png)

## Features
* **Menu photo translation:** Uses Google Gemini to read a menu photo and translate dish names, descriptions, and categories into English.  
* **Dish information:** Displays prices, likely ingredients, and possible allergens.  
* **Dietary preferences:** Lets users specify allergies, a diet (pescatarian, vegetarian or vegan), and ingredients they dislike, then shows relevant warnings.  
* **AI menu assistant:** Answers questions about the menu, such as "What is the local specialty?", "Which dish is the most expensive?", "Which dish is the cheapest?", or "What would be a good choice for a light meal?"  
* **PayPal Sandbox checkout:** Lets users select dishes, add a tip, and go through a test payment flow using PayPal Sandbox.  
* **Digital receipt:** Receipts can be in English only, or in English and the menu's original language.  
* **Email receipt:** Can send the receipt by email using Resend (requires a Resend API key).

## How it works
1. **Set your preferences.** Select allergies, a diet (pescatarian, vegetarian or vegan), and ingredients you dislike.  
2. **Take a menu photo.** Upload or take a picture of a restaurant menu.  
3. **Translate and review.** The app uses Gemini to read the menu and present the dish names, descriptions, and categories in English.  
4. **Check the dishes.** Review prices, likely ingredients, and possible allergens, including warnings based on your preferences.  
5. **Ask the AI.** Get help understanding the menu and choosing dishes.  
6. **Choose and pay.** Select dishes, add a tip, and complete the PayPal Sandbox checkout.  
7. **Get your receipt.** View your receipt in English, or in English and the menu's original language, and, if email is configured, receive it by email.

## Built with
| Technology | Purpose |
| ----- | ----- |
| Java | Main application language |
| Spring Boot | Backend framework |
| HTML, CSS, JavaScript | Frontend |
| Google Gemini API | Menu reading, translation, and AI-powered menu questions |
| PayPal REST API (Sandbox) | Test checkout and payment flow |
| Resend (optional) | Email delivery for receipts |

## Testing and feedback
I asked one person to try the application and go through its main flow. They reported that the app was easy to understand and that the features worked as expected. Based on this initial feedback, I did not make changes to the user flow.

This was an initial test with one person, so more testing with different users, menus, languages, and dietary preferences would be useful to identify further improvements.

## Future improvements
* **Support more translation directions and languages.** The current experience translates menus into English. A future version could let users choose their preferred language and translate in both directions, for example, from a local menu into English and from English into the local language.  
* **More extensive testing.** Test with more people, different restaurant menus, and a wider range of languages and dietary preferences.  
* **Improve allergy verification.** Make it easier for users to confirm ingredients and possible allergens with restaurant staff. AI-generated ingredient and allergen information should remain a guide, not a guarantee.  
* **Expand payment options.** Explore integration with real restaurant payment systems beyond the PayPal Sandbox prototype.

## Important note about allergies
Ingredients and allergens identified by AI are estimates and may be incomplete or inaccurate. This application cannot guarantee that a dish is safe for someone with an allergy. Always confirm ingredients and food-preparation practices directly with restaurant staff before ordering.

## What was built before and during the Buildathon
* **Before November 8, 2026:** The first version of menu photo reading and translation was developed.  
* **From November 8, 2026:** PayPal Sandbox payment, allergy warnings, AI chat, receipts, dietary preferences, and the updated visual theme were added.

## How to run it
### Requirements
* Java 21 or newer  
* A Google Gemini API key  
* PayPal Sandbox credentials

### Environment variables
Set the following environment variables before starting the application:

| Variable | Required | Purpose |
| ----- | ----- | ----- |
| GEMINI\_API\_KEY | Yes | Authenticates requests to Google Gemini |
| PAYPAL\_CLIENT\_ID | Yes | PayPal Sandbox client ID |
| PAYPAL\_CLIENT\_SECRET | Yes | PayPal Sandbox client secret |
| GEMINI\_MODEL | No | Optional Gemini model configuration |
| RESEND\_API\_KEY | No | Enables email receipts |
| RESEND\_FROM | No | Sender address for email receipts |

### Run the application
On macOS or Linux:

```
./mvnw spring-boot:run
```

On Windows:

```
mvnw.cmd spring-boot:run
```

Then open http://localhost:8080 in your browser.

## Credits
This is a solo project. I used Claude (by Anthropic) as an AI assistant to help with coding and writing. The technologies, libraries, and APIs used are listed in the Built with section.

## License
MIT
