"use client";

import React, { useCallback, useEffect } from "react";
import {
  Editor,
  EditorContent,
  JSONContent,
  useEditor,
  useEditorState,
} from "@tiptap/react";
import Image from '@tiptap/extension-image'
import StarterKit from "@tiptap/starter-kit";
import FileHandler from '@tiptap/extension-file-handler'
import { BUTTON_BASE_CLASS } from "../Button/DefaultButton";
import TextAlign from '@tiptap/extension-text-align'

import FormatBoldRoundedIcon from '@mui/icons-material/FormatBoldRounded';
import FormatItalicRoundedIcon from '@mui/icons-material/FormatItalicRounded';
import UndoRoundedIcon from '@mui/icons-material/UndoRounded';
import RedoRoundedIcon from '@mui/icons-material/RedoRounded';
import FormatListBulletedRoundedIcon from '@mui/icons-material/FormatListBulletedRounded';

import FormatAlignLeftRoundedIcon from '@mui/icons-material/FormatAlignLeftRounded';
import FormatAlignCenterRoundedIcon from '@mui/icons-material/FormatAlignCenterRounded';
import FormatAlignRightRoundedIcon from '@mui/icons-material/FormatAlignRightRounded';

import PanoramaRoundedIcon from '@mui/icons-material/PanoramaRounded';
import LinkRoundedIcon from '@mui/icons-material/LinkRounded';
import Resizer from "react-image-file-resizer";

export interface RichTextEditorProps {
  value: string;
  onChange: (nextValue: string) => void;
  placeholder?: string;
  disabled?: boolean;
  className?: string;
  hideConfig?: boolean;
  autoGrow?: boolean;
}

interface EditorMenuProps {
  editor: Editor | null;
}

function fileToBase64(file: File) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

const resizeFile = (file: File) =>
  new Promise((resolve) => {
    Resizer.imageFileResizer(
      file,
      2000, // maxWidth
      2000, // maxHeight
      "PNG", // compressFormat (JPEG, PNG, WEBP)
      80, // quality (0 to 100)
      0, // rotation
      (uri) => {
        resolve(uri);
      },
      "file" // outputType: "base64" | "blob" | "file"
    );
  });

 

function EditorMenu({ editor }: EditorMenuProps) {
  const editorState = useEditorState({
    editor,
    selector: ({ editor: currentEditor }) => {
      if (!currentEditor) return null;

      return {
        bold: currentEditor.isActive("bold"),
        italic: currentEditor.isActive("italic"),
        heading: currentEditor.isActive("heading", { level: 2 }),
        bulletList: currentEditor.isActive("bulletList"),
        canUndo: currentEditor.can().chain().focus().undo().run(),
        canRedo: currentEditor.can().chain().focus().redo().run(),
        alignLeft: currentEditor.isActive({textAlign: "left"}),
        alignCenter: currentEditor.isActive({textAlign: "center"}),
        alignRight: currentEditor.isActive({textAlign: "right"}),

      };
    },
  });

  if (!editor || !editorState) return null;

  const btnClass = (active: boolean) =>
    `${BUTTON_BASE_CLASS} h-6 min-w-9 border px-3 text-sm ${
      active
        ? "border-outline bg-accent-dark text-white"
        : "border-transparent bg-white text-slate-700 hover:bg-slate-100"
    }`;



  return (
    <div className="flex shrink-0 flex-wrap gap-1 border-b border-outline bg-container-indent p-3">
      <button
        type="button"
        onClick={() => editor.chain().focus().toggleBold().run()}
        disabled={!editor.can().chain().focus().toggleBold().run()}
        aria-label="Bold"
        aria-pressed={editorState.bold}
        className={btnClass(editorState.bold)}
      >
        <FormatBoldRoundedIcon fontSize="small"/>
      </button>

      <button
        type="button"
        onClick={() => editor.chain().focus().toggleItalic().run()}
        disabled={!editor.can().chain().focus().toggleItalic().run()}
        aria-label="Italic"
        aria-pressed={editorState.italic}
        className={btnClass(editorState.italic)}
      >
        <FormatItalicRoundedIcon fontSize="small"/>
      </button>
      <button
        type="button"
        onClick={() => editor.chain().focus().toggleHeading({ level: 2 }).run()}
        aria-pressed={editorState.heading}
        className={btnClass(editorState.heading)}
      >
        H2
      </button>
      
      <button
        type="button"
        onClick={() => editor.chain().focus().toggleBulletList().run()}
        aria-pressed={editorState.bulletList}
        className={btnClass(editorState.bulletList)}
      >
      
        <FormatListBulletedRoundedIcon fontSize="small"/>
      </button>


      {/* Text Align :============================================*/}

      <div className="mx-1.5"/>

      <button
        type="button"
        onClick={() => editor.chain().focus().setTextAlign("left").run()}
   
        className={btnClass(editorState.alignLeft)}
      >
      
        <FormatAlignLeftRoundedIcon fontSize="small"/>
      </button>

      <button
        type="button"
        onClick={() => editor.chain().focus().setTextAlign("center").run()}

        className={btnClass(editorState.alignCenter)}
      >
      
        <FormatAlignCenterRoundedIcon fontSize="small"/>
      </button>

      <button
        type="button"
        onClick={() => editor.chain().focus().setTextAlign("right").run()}

        className={btnClass(editorState.alignRight)}
      >
      
        <FormatAlignRightRoundedIcon fontSize="small"/>
      </button>

      {/* Images, Links :============================================*/}

      <div className="mx-1.5"/>

      <button
        type="button"
        onClick={() => addImage()}
        aria-pressed={editorState.bold}
        className={btnClass(editorState.bold)}
      >
        <PanoramaRoundedIcon fontSize="small"/>
      </button>

      <button
        type="button"
        onClick={() => addImage()}
        aria-pressed={editorState.bold}
        className={btnClass(editorState.bold)}
      >
        <LinkRoundedIcon fontSize="small"/>
      </button>
      {/* Undo / Redo :============================================*/}

      <div className="flex-1"/>

      <section>

        
        <button
          type="button"
          onClick={() => editor.chain().focus().undo().run()}
          disabled={!editorState.canUndo}
          aria-label="Undo"
          className={btnClass(false)}
        >
          <UndoRoundedIcon fontSize="small"/>
        </button>
              
        <button
          type="button"
          onClick={() => editor.chain().focus().redo().run()}
          disabled={!editorState.canRedo}
          aria-label="Redo"
          className={btnClass(false)}
        >
          <RedoRoundedIcon fontSize="small"/>
        </button>

      </section>

    </div>
  );
}

export const EMPTY_DOC: JSONContent = {
  type: "doc",
  content: [{ type: "paragraph" }],
};

export function RichTextEditor({
  value,
  onChange,
  disabled = false,
  hideConfig = false,
  className = "",
  autoGrow = false,
}: RichTextEditorProps) {


  const editor = useEditor({
    extensions: [
      StarterKit, 
      Image.configure({
        allowBase64: true,
        resize: {
          enabled: true,
          directions: ['top-left', 'top-right', 'bottom-left', 'bottom-right'],
          minWidth: 50,
          minHeight: 50,
          alwaysPreserveAspectRatio: true,
        },
      }),
    TextAlign.configure({
      types: ['heading', 'paragraph'],
    }),

    FileHandler.configure({
      allowedMimeTypes: ['image/png', 'image/jpeg', 'image/gif', 'image/webp'],
      consumePasteEvent: true,
      onPaste: async (currentEditor, files: File[]) => {
        for (const file of files) {
          const resizedFile: File = await resizeFile(file);
          const base64Url = await fileToBase64(resizedFile)

          currentEditor
            .chain()
            .focus()
            .setImage({ src: base64Url, alt: file.name })
            .run()
        }
      },
    })],
    content: value || EMPTY_DOC,
    editable: !disabled,
    immediatelyRender: false,
    editorProps: {
      attributes: {
        class:
          "outline-none focus:outline-none focus-visible:outline-none focus:ring-0 focus-visible:ring-0",
      },
    },
    onUpdate: ({ editor: currentEditor }) => {
      onChange(currentEditor.getHTML());
    },
  });



  useEffect(() => {
    if (!editor) return;
    editor.setEditable(!disabled);
  }, [editor, disabled]);

  // Sync external updates (e.g., loading a different record or resetting to EMPTY_DOC)
// Sync when loading an existing record or resetting after submit
  useEffect(() => {
    if (!editor) return;
    if (editor.getHTML() !== (value || "<p></p>")) {
      editor.commands.setContent(value || EMPTY_DOC, false);
    }
  }, [editor, value]);

  return (
    <div
      className={`editor-classes flex min-w-0 flex-col w-full overflow-hidden rounded-lg border border-slate-300 bg-white ${autoGrow ? "" : "min-h-0 flex-1"} ${className}`}
    >
      <EditorMenu editor={editor} />
      <EditorContent
        editor={editor}
        className={`prose max-w-none overflow-y-auto p-3 text-text-dark mx-32 scrollbar-none ${autoGrow ? "max-h-48 flex-none" : "min-h-0 flex-1"}`}
      />
    </div>
  );
}