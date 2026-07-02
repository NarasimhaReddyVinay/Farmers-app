package com.project.farmingapp.view.user

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.gms.tasks.Continuation
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import com.project.farmingapp.R
import com.project.farmingapp.adapter.PostListUserProfileAdapter
import com.project.farmingapp.utilities.CellClickListener
import com.project.farmingapp.viewmodel.UserDataViewModel
import com.project.farmingapp.viewmodel.UserProfilePostsViewModel
import com.project.farmingapp.databinding.FragmentUserBinding
import java.io.IOException
import java.util.*

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [UserFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class UserFragment : Fragment(), CellClickListener {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null  
    private val PICK_IMAGE_REQUEST = 71
    private var filePath: Uri? = null
    private var postID: UUID? = null
    private var storageReference: StorageReference? = null
    private var bitmap: Bitmap? = null
    private var uploadProfOrBack: Int? = null

    private val firebaseFirestore = FirebaseFirestore.getInstance()
    private val firebaseAuth = FirebaseAuth.getInstance()
    private lateinit var viewModel: UserProfilePostsViewModel
    private lateinit var userDataViewModel: UserDataViewModel
    private var _binding: FragmentUserBinding? = null
    private val binding get() = _binding!!
  
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }


        viewModel = ViewModelProviders.of(requireActivity())
            .get<UserProfilePostsViewModel>(UserProfilePostsViewModel::class.java)

        userDataViewModel = ViewModelProviders.of(requireActivity())
            .get<UserDataViewModel>(UserDataViewModel::class.java)
      
        storageReference = FirebaseStorage.getInstance().reference
        firebaseAuth.currentUser?.email?.let { viewModel.getAllPosts(it) }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserBinding.inflate(inflater, container, false)

        viewModel.liveData1.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                viewModel.getAllPostsOfUser(it)
            }
        })


        viewModel.liveData2.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                Log.d("Live Data In Frag", it.toString())
            }
        })

        viewModel.userProfilePostsLiveData2.observe(viewLifecycleOwner, Observer {
            Log.d("Some Part 2", it.toString())
        })

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment UserFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            UserFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        @Suppress("DEPRECATION")
        setHasOptionsMenu(true)
        (activity as AppCompatActivity).supportActionBar?.title = "Profile"

        binding.cityEditUserProfile.visibility = View.GONE

        viewModel.userProfilePostsLiveData.observe(viewLifecycleOwner, Observer {

            Log.d("Some Part", it.toString())
        })

        userDataViewModel.userliveData.observe(viewLifecycleOwner, Observer {
            Log.d("User Fragment", it.data.toString())
        })


        binding.uploadProgressBarProfile.visibility = View.GONE
        binding.uploadBackProgressProfile.visibility = View.GONE


        binding.uploadUserBackgroundImage.setOnClickListener {
            val intent = Intent()
            intent.type = "image/* video/*"
            intent.action = Intent.ACTION_PICK
            @Suppress("DEPRECATION")
            startActivityForResult(
                Intent.createChooser(intent, "Select Picture"),
                PICK_IMAGE_REQUEST
            )
            uploadProfOrBack = 1

            Toast.makeText(requireActivity().applicationContext, "Uploading Background Image", Toast.LENGTH_SHORT).show()
        }

        binding.uploadProfilePictureImage.setOnClickListener {
            val intent = Intent()
            intent.type = "image/* video/*"
            intent.action = Intent.ACTION_PICK
            @Suppress("DEPRECATION")
            startActivityForResult(
                Intent.createChooser(intent, "Select Picture"),
                PICK_IMAGE_REQUEST
            )
            uploadProfOrBack = 0
            Toast.makeText(requireActivity().applicationContext, "Uploading your Image", Toast.LENGTH_SHORT).show()
        }


        userDataViewModel.userliveData.observe(viewLifecycleOwner, Observer {
            Log.d("User Data in VM Frag", it.get("name").toString())
            Log.d("Data in User", it.toString())
            binding.userNameUserProfileFrag.text = it.getString("name")
            val city = it.getString("city")
            if(city == null){
                binding.userCityUserProfileFrag.text = "City: "
            } else{
                binding.userCityUserProfileFrag.text = "City: " + it.getString("city")
            }

            if(it.get("profileImage") == null || it.getString("profileImage").isNullOrBlank()){
                binding.uploadProfilePictureImage.visibility = View.VISIBLE
            } else{
                binding.uploadProfilePictureImage.visibility = View.GONE
                Glide.with(requireActivity().applicationContext).load(it.get("profileImage"))
                    .into(binding.userImageUserFrag)
            }


            if(it.get("backImage") == null || it.getString("backImage").isNullOrBlank()){
                binding.uploadUserBackgroundImage.visibility = View.VISIBLE
            } else{
                binding.uploadUserBackgroundImage.visibility = View.GONE
                Glide.with(requireActivity().applicationContext).load(it.getString("backImage"))
                    .into(binding.userBackgroundImage)
            }

            @Suppress("UNCHECKED_CAST")
            val posts = it.get("posts") as List<String>
            binding.userPostsCountUserProfileFrag.text = "Posts: " + posts.size.toString()
            binding.userEmailUserProfileFrag.text = firebaseAuth.currentUser?.email
            val about = it.getString("about")

            if (about == null || about == "") {
                binding.aboutValueUserProfileFrag.visibility = View.GONE
                binding.aboutValueEditUserProfileFrag.visibility = View.GONE
                binding.saveBtnAboutUserProfileFrag.visibility = View.GONE
            } else {
                binding.aboutValueUserProfileFrag.visibility = View.VISIBLE
                binding.aboutValueEditUserProfileFrag.visibility = View.GONE
                binding.saveBtnAboutUserProfileFrag.visibility = View.GONE
                binding.aboutValueUserProfileFrag.text = about
            }

        })

        binding.imageEdit.setOnClickListener {
            binding.uploadProfilePictureImage.visibility = View.VISIBLE
            binding.uploadUserBackgroundImage.visibility = View.VISIBLE
            binding.imageChecked.visibility = View.VISIBLE
            binding.imageEdit.visibility = View.GONE
            binding.cityEditUserProfile.setText(binding.userCityUserProfileFrag.text.toString().removePrefix("City: "))
            binding.cityEditUserProfile.visibility = View.VISIBLE
            binding.aboutValueEditUserProfileFrag.visibility = View.VISIBLE
            binding.aboutValueEditUserProfileFrag.setText(binding.aboutValueUserProfileFrag.text.toString())
            binding.aboutValueUserProfileFrag.visibility = View.GONE
        }

        binding.imageChecked.setOnClickListener {
            binding.uploadProfilePictureImage.visibility = View.GONE
            binding.uploadUserBackgroundImage.visibility = View.GONE
            binding.imageEdit.visibility = View.VISIBLE
            binding.cityEditUserProfile.visibility = View.GONE
            binding.imageChecked.visibility = View.GONE
            userDataViewModel.updateUserField(requireActivity().applicationContext, firebaseAuth.currentUser?.email.toString(), binding.aboutValueEditUserProfileFrag.text.toString(), binding.cityEditUserProfile.text.toString())
            userDataViewModel.getUserData(firebaseAuth.currentUser?.email.toString())
            binding.aboutValueEditUserProfileFrag.visibility = View.GONE
            binding.aboutValueUserProfileFrag.visibility = View.VISIBLE
        }
    }


    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            if (data == null || data.data == null) {
                return
            }

            filePath = data.data
            try {

                @Suppress("DEPRECATION")
                bitmap = MediaStore.Images.Media.getBitmap(requireActivity().contentResolver, filePath)

                if(bitmap!=null){
                    Log.d("UserFragment", bitmap.toString())

                    if(uploadProfOrBack == 0){
                        binding.uploadProgressBarProfile.visibility = View.VISIBLE
                        binding.uploadProfilePictureImage.visibility = View.GONE
                    } else if(uploadProfOrBack == 1){
                        binding.uploadBackProgressProfile.visibility = View.VISIBLE
                        binding.uploadUserBackgroundImage.visibility = View.GONE
                    }

                    uploadImage2()
                }

            } catch (e: IOException) {
                e.printStackTrace()
            }
        }

    }


    private fun uploadImage2() {
        if (filePath != null) {
            postID = UUID.randomUUID()
            val ref = storageReference?.child("users/" + postID.toString())
            val uploadTask = ref?.putFile(filePath!!)
            Log.d("UserFragment", filePath.toString())
            uploadTask?.continueWithTask(Continuation<UploadTask.TaskSnapshot, Task<Uri>> { task ->
                if (!task.isSuccessful) {
                    Toast.makeText(requireActivity().applicationContext, "Error in Uploading", Toast.LENGTH_SHORT).show()
                    task.exception?.let {
                        throw it
                    }
                }
                return@Continuation ref.downloadUrl
            })?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val downloadUri = task.result
                    Toast.makeText(requireActivity().applicationContext, "Uploading...", Toast.LENGTH_SHORT).show()
                    uploadUserPhotos(downloadUri.toString())

                } else {
                    // Handle failures
                    Toast.makeText(requireActivity().applicationContext, "Error", Toast.LENGTH_SHORT).show()
                    binding.uploadProgressBarProfile.visibility = View.GONE
                    binding.uploadBackProgressProfile.visibility = View.GONE
                    binding.uploadUserBackgroundImage.visibility = View.VISIBLE
                    binding.uploadProfilePictureImage.visibility = View.VISIBLE
                }
            }?.addOnFailureListener {
                Toast.makeText(requireActivity().applicationContext, "Error2", Toast.LENGTH_SHORT).show()
                binding.uploadProgressBarProfile.visibility = View.GONE
                binding.uploadBackProgressProfile.visibility = View.GONE
                binding.uploadUserBackgroundImage.visibility = View.VISIBLE
                binding.uploadProfilePictureImage.visibility = View.VISIBLE
            }
        }
    }




    fun uploadUserPhotos(uri: String?){

        if(uploadProfOrBack == 0){
            firebaseFirestore.collection("users").document(firebaseAuth.currentUser!!.email!!)
                .update(mapOf(
                    "profileImage" to uri
                ))
                .addOnSuccessListener {
                    Toast.makeText(requireActivity().applicationContext, "Profile Updated", Toast.LENGTH_SHORT).show()
                    binding.uploadProgressBarProfile.visibility = View.GONE
                    binding.imageEdit.visibility = View.VISIBLE
                    binding.imageChecked.visibility = View.GONE
                    binding.userImageUserFrag.setImageBitmap(bitmap)
                    userDataViewModel.getUserData(firebaseAuth.currentUser!!.email.toString())
                }
                .addOnFailureListener {
                    binding.uploadProgressBarProfile.visibility = View.GONE
                    binding.userImageUserFrag.visibility = View.VISIBLE
                    Toast.makeText(requireActivity().applicationContext, "Failed to Update Profile", Toast.LENGTH_SHORT).show()

                }
        }
        else if(uploadProfOrBack == 1){
            firebaseFirestore.collection("users").document(firebaseAuth.currentUser!!.email!!)
                .update(mapOf(
                    "backImage" to uri
                ))
                .addOnSuccessListener {
                    Toast.makeText(requireActivity().applicationContext, "Profile Updated 2", Toast.LENGTH_SHORT).show()
                    binding.uploadBackProgressProfile.visibility = View.GONE
                    binding.userBackgroundImage.setImageBitmap(bitmap)
                    binding.imageEdit.visibility = View.VISIBLE
                    binding.imageChecked.visibility = View.GONE
                    userDataViewModel.getUserData(firebaseAuth.currentUser!!.email.toString())
                }
                .addOnFailureListener {
                    binding.uploadBackProgressProfile.visibility = View.GONE
                    binding.userBackgroundImage.setImageBitmap(bitmap)
                    Toast.makeText(requireActivity().applicationContext, "Failed to Update Profile", Toast.LENGTH_SHORT).show()
                }
        }


    }

    override fun onCellClickListener(name: String) {
        val dialog = AlertDialog.Builder(activity)

        dialog.setTitle("Your Post")
            .setMessage("Do you want to edit your post?")
            .setPositiveButton("View") { _, _ ->

            }
            .setNegativeButton("Delete") { _, _ ->
                firebaseAuth.currentUser?.email?.let { userDataViewModel.deleteUserPost(it, name) }
                userDataViewModel.getUserData(firebaseAuth.currentUser?.email.toString())
                firebaseAuth.currentUser?.email?.let { viewModel.getAllPosts(it) }
            }
            .setNeutralButton("Cancel"){
                _, _ ->

            }
            .show()

        Toast.makeText(requireActivity().applicationContext, "You Clicked$name", Toast.LENGTH_SHORT).show()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        @Suppress("DEPRECATION")
        super.onActivityCreated(savedInstanceState)
        viewModel.liveData3.observe(viewLifecycleOwner, Observer {
            Log.d("All Posts", it.toString())
            val postAdapter = PostListUserProfileAdapter(requireActivity().applicationContext, it, this)
            binding.userProfilePostsRecycler.adapter = postAdapter

            binding.userProfilePostsRecycler.layoutManager =
                LinearLayoutManager(requireActivity().applicationContext)
            postAdapter.notifyDataSetChanged()

        })
    }
}
