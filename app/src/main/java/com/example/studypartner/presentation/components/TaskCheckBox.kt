package com.example.studypartner.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun TaskCheckBox(
    isComplete: Boolean,
    borderColor: Color,
    onCheckBoxClick: () -> Unit
){
    Box(
       modifier = Modifier
           .size(25.dp)
           .clip(CircleShape)
           .border(2.dp,borderColor, CircleShape)
           .clickable(
               interactionSource = remember { MutableInteractionSource() },
               indication = null,

           ) {
               onCheckBoxClick()
           }
    ){
        AnimatedVisibility(visible = isComplete) {
                Icon(
                    modifier = Modifier
                        .size(20.dp),
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null
                )
        }
    }
}