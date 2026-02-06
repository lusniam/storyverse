import React, { useState } from 'react';
import { X, Plus } from 'lucide-react';

const TagInput = ({ tags = [], onChange, placeholder = "Dodaj tag..." }) => {
  const [inputValue, setInputValue] = useState('');

  const handleAddTag = (e) => {
    e.preventDefault();
    const newTag = inputValue.trim().toLowerCase();
    
    if (newTag && !tags.includes(newTag)) {
      onChange([...tags, newTag]);
      setInputValue('');
    }
  };

  const handleRemoveTag = (tagToRemove) => {
    onChange(tags.filter(tag => tag !== tagToRemove));
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      handleAddTag(e);
    } else if (e.key === 'Backspace' && !inputValue && tags.length > 0) {
      // Remove last tag when backspace is pressed on empty input
      onChange(tags.slice(0, -1));
    }
  };

  return (
    <div>
      <div className="flex flex-wrap gap-2 mb-2">
        {tags.map((tag, index) => (
          <span
            key={index}
            className="inline-flex items-center gap-1 px-3 py-1 bg-primary-100 text-primary-800 rounded-full text-sm font-medium"
          >
            #{tag}
            <button
              type="button"
              onClick={() => handleRemoveTag(tag)}
              className="hover:text-primary-900 transition-colors"
            >
              <X className="h-3 w-3" />
            </button>
          </span>
        ))}
      </div>
      
      <div className="flex gap-2">
        <input
          type="text"
          value={inputValue}
          onChange={(e) => setInputValue(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder={placeholder}
          className="input-field flex-1"
          maxLength={30}
        />
        <button
          type="button"
          onClick={handleAddTag}
          className="btn-secondary flex items-center gap-1"
          disabled={!inputValue.trim()}
        >
          <Plus className="h-4 w-4" />
          Dodaj
        </button>
      </div>
      
      <p className="text-xs text-secondary-500 mt-1">
        Naciśnij Enter lub kliknij "Dodaj" aby dodać tag. Możesz użyć backspace aby usunąć ostatni tag.
      </p>
    </div>
  );
};

export default TagInput;
