package spog.krsna.sp_gm.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Light Color Scheme - Based on Bhagavad Gita As It Is cover
private val LightColorScheme = lightColorScheme(
    primary = DivineGold,              // Golden yellow - primary actions
    onPrimary = DeepMaroon,            // Maroon text on gold
    primaryContainer = WarmGold,        // Light gold container
    onPrimaryContainer = DeepMaroon,    // Maroon text on gold container
    
    secondary = KrishnaBlue,            // Sky blue - secondary actions
    onSecondary = PureWhite,            // White text on blue
    secondaryContainer = LightBlue,     // Light blue container
    onSecondaryContainer = DeepMaroon,   // Maroon text on blue container
    
    tertiary = GoldenOrange,           // Golden orange - tertiary
    onTertiary = PureWhite,             // White text on orange
    tertiaryContainer = LightGold,      // Light gold container
    onTertiaryContainer = DeepMaroon,    // Maroon text on gold container
    
    background = OffWhite,              // Cream white background
    onBackground = DeepMaroon,          // Maroon text on background
    
    surface = PureWhite,                // White surface
    onSurface = DeepMaroon,             // Maroon text on surface
    surfaceVariant = CardGold,          // Light gold for cards
    onSurfaceVariant = DeepMaroon,      // Maroon text on cards
    
    error = Color(0xFFBA1A1A),         // Error red
    onError = PureWhite,                // White text on error
    errorContainer = Color(0xFFFFDAD6),  // Light error container
    onErrorContainer = Color(0xFF410002), // Dark error text
    
    outline = DeepMaroon,               // Maroon outline
    outlineVariant = LightMaroon,       // Light maroon outline variant
)

// Dark Color Scheme - Rich maroon background with gold accents
private val DarkColorScheme = darkColorScheme(
    primary = DivineGold,               // Golden yellow - primary actions
    onPrimary = DeepMaroon,             // Maroon text on gold
    primaryContainer = WarmGold,         // Light gold container
    onPrimaryContainer = DeepMaroon,      // Maroon text on gold container
    
    secondary = KrishnaBlue,             // Sky blue - secondary actions
    onSecondary = PureWhite,            // White text on blue
    secondaryContainer = LightBlue,      // Light blue container
    onSecondaryContainer = PureWhite,     // White text on blue container
    
    tertiary = GoldenOrange,             // Golden orange - tertiary
    onTertiary = PureWhite,              // White text on orange
    tertiaryContainer = LightGold,       // Light gold container
    onTertiaryContainer = DeepMaroon,     // Maroon text on gold container
    
    background = BackgroundMaroon,      // Deep maroon background
    onBackground = PureWhite,            // White text on background
    
    surface = SurfaceMaroon,             // Maroon surface
    onSurface = PureWhite,               // White text on surface
    surfaceVariant = CardMaroon,         // Lighter maroon for cards
    onSurfaceVariant = PureWhite,         // White text on cards
    
    error = Color(0xFFFFB4AB),           // Light error
    onError = Color(0xFF690005),          // Dark error text
    errorContainer = Color(0xFF93000A),  // Dark error container
    onErrorContainer = Color(0xFFFFDAD6), // Light error text
    
    outline = DivineGold,                // Gold outline
    outlineVariant = WarmGold,           // Warm gold outline variant
)

@Composable
fun SPGMTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic color to use our custom scheme
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
