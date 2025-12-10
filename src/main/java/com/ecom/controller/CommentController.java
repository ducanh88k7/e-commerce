package com.ecom.controller;

import com.ecom.config.CustomUserDetails;
import com.ecom.dto.CommentRequest;
import com.ecom.dto.CommentResponse;
import com.ecom.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.beans.Customizer;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> addComment(
            Authentication auth,
            @RequestBody CommentRequest commentRequest
            ){
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId = customUserDetails.getUserId();
        return ResponseEntity.ok((commentService.addComment(userId,commentRequest)));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(
            Authentication auth,
            @PathVariable Long id
    ){
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId = customUserDetails.getUserId();
        commentService.deleteComment(userId,id);
        return ResponseEntity.ok().build();
    }

}
