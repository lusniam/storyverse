package com.storyverse.service;

import com.storyverse.dto.LibraryResponse;
import com.storyverse.dto.StoryResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class LibraryService {

    @Autowired
    private LibraryRepository libraryRepository;

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private StoryService storyService;

    public List<Library> getMyLibrary() {
        User currentUser = authService.getCurrentUser();
        return libraryRepository.findByUser(currentUser);
    }

    public List<LibraryResponse> getMyLibraryResponses() {
        User currentUser = authService.getCurrentUser();
        List<Library> libraries = libraryRepository.findByUser(currentUser);
        return libraries.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public Library addToLibrary(Integer storyId, String status) {
        User currentUser = authService.getCurrentUser();
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        Library.LibraryId libraryId = new Library.LibraryId(currentUser.getId(), storyId);
        Optional<Library> existing = libraryRepository.findById(libraryId);

        Library library;
        if (existing.isPresent()) {
            library = existing.get();
            library.setStatus(Library.Status.valueOf(status.toLowerCase()));
        } else {
            library = new Library();
            library.setUser(currentUser);
            library.setStory(story);
            library.setStatus(Library.Status.valueOf(status.toLowerCase()));
        }

        return libraryRepository.save(library);
    }

    public Library updateLibraryItem(Integer storyId, String status) {
        User currentUser = authService.getCurrentUser();
        Library.LibraryId libraryId = new Library.LibraryId(currentUser.getId(), storyId);
        
        Library library = libraryRepository.findById(libraryId)
                .orElseThrow(() -> new RuntimeException("Story not found in library"));

        library.setStatus(Library.Status.valueOf(status.toLowerCase()));
        return libraryRepository.save(library);
    }

    public void removeFromLibrary(Integer storyId) {
        User currentUser = authService.getCurrentUser();
        Library.LibraryId libraryId = new Library.LibraryId(currentUser.getId(), storyId);
        
        if (libraryRepository.existsById(libraryId)) {
            libraryRepository.deleteById(libraryId);
        }
    }

    public boolean isInLibrary(Integer storyId) {
        User currentUser = authService.getCurrentUser();
        Library.LibraryId libraryId = new Library.LibraryId(currentUser.getId(), storyId);
        return libraryRepository.existsById(libraryId);
    }

    private LibraryResponse convertToResponse(Library library) {
        LibraryResponse response = new LibraryResponse();
        response.setUserId(library.getUser().getId());
        response.setUsername(library.getUser().getUsername());
        
        Story story = library.getStory();
        StoryResponse storyResponse = new StoryResponse();
        storyResponse.setId(story.getId());
        storyResponse.setTitle(story.getTitle());
        storyResponse.setDescription(story.getDescription());
        storyResponse.setCoverImage(story.getCoverImage());
        storyResponse.setCreatedAt(story.getCreatedAt());
        storyResponse.setUpdatedAt(story.getUpdatedAt());
        storyResponse.setAuthorId(story.getUser().getId());
        storyResponse.setAuthorName(story.getUser().getUsername());
        
        response.setStory(storyResponse);
        response.setStatus(library.getStatus().name());
        response.setCreatedAt(library.getCreatedAt());
        
        return response;
    }

    public LibraryResponse convertLibraryToResponse(Library library) {
        return convertToResponse(library);
    }
}

