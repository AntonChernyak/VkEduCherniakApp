package com.example.vkeducherniakapp.presentation.ui.appdetails

sealed interface AppDetailsEvent {
    data object UnderDevelopment : AppDetailsEvent
    data object WishlistError : AppDetailsEvent
}