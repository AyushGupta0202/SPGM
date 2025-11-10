# Srila Prabhupada's Geeta Marathon!

### To assist Srila Prabhupada fulfill the vision of his Guru Maharaj Srila Bhakti Siddhanta Thakur Maharaj Prabhupada to fulfill the vision of Lord Sri Krsna Chaitanya Mahaprabhu in spreading Lord Sri Krsna's divine message and eventually Krsna Prem which is the ultimate goal of life.

### Bhagavad Geeta Distribution counter.

## Requirements
### Screens
1. Signup (Via Firebase): 
    - Signup via Phone Number + OTP
    - Signup via Google account / gmail
    - Signup via Email + Password
    - If signing up via Email / Phone Number, another screen to take name in the input.
    - In Google / gmail login, automatically fetch the name from the account and prefill the name input screen.
    - Name must be not null and not blank.
    - CTA to continue to the home screen.
    - "Skip" CTA top right to skip signing up to home screen
    - Save signup info, navigate directly to home screen from the next launch onwards.

2. Login (Via Firebase):
    - Login via registered Phone Number + OTP
    - Login via Google account / gmail
    - Login via Email + Password
    - Save login info, navigate directly to home screen from the next launch onwards.

3. Home Screen (""):
    - Top label "All glories to Srila Prabhupada!"
    - Two button CTAs:
        - Button 1 -> Label: "Bhagavad Geeta Hindi".
        - Button 2 -> Label: "Bhagavad Geeta English"
    - Button CTA click: Increase the counter of the respective Bhagavad Geeta (Hindi/English) locally (persistent storage) and remotely on firebase.
    - Local + Remote sync on home screen launch
    - Bottom Labels: Bhagavad Geeta Hindi: ${bhagavad_geeta_hindi_count}, Bhagavad Geeta English: ${bhagavad_geeta_english_count}, total Bhagavad Geetas: ${total_bhagavad_geeta_count} (addition of former two)
    - Top right, gear icon CTA that will launch an edit screen to edit the hindi and english bhagavad geeta numbers.

4. Edit Screen:
    - Back icon CTA at top left to navigate back.
    - Two cards. Each card will have a label at top left calling the respective bhagavad geeta name, a numeric text input, a CTA. On CTA click, validate numeric values (natural numbers) only then show a confirmation dialog with the bhagavad geeta name and entered value. Sync the local and remote with the update values.

## Architecture & Features
- Android MVI (Model View Intent) + Clean architecture
- Elegant UI. Colour scheme based on ![Bhagavad Gita As It is](bhagavad_geeta_as_it_is_cover.webp)
- Firebase for login/signup + remote data sync for the current user.
- Use ![Bhagavad Gita As It is](bhagavad_geeta_as_it_is_cover.webp) for the app icon too.
        