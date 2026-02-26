from rest_framework import viewsets, status
from rest_framework.response import Response
from rest_framework.decorators import action
from rest_framework.permissions import IsAuthenticated
from django.db import models
from django.contrib.auth.models import User
from django.contrib.auth import authenticate
from .models import Profile, SOSAlert, Document, Guardianship
from .serializers import UserSerializer, ProfileSerializer, SOSAlertSerializer, DocumentSerializer, GuardianshipSerializer

class AuthViewSet(viewsets.ViewSet):
    @action(detail=False, methods=['post'])
    def register(self, request):
        serializer = UserSerializer(data=request.data)
        if serializer.is_valid():
            user = serializer.save()
            role = request.data.get('role', 'user')
            Profile.objects.get_or_create(user=user, defaults={'role': role})
            return Response({'status': 'ok', 'user_id': user.id}, status=status.HTTP_201_CREATED)
        return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

    @action(detail=False, methods=['post'])
    def login(self, request):
        from rest_framework_simplejwt.tokens import RefreshToken
        username = request.data.get('username')
        password = request.data.get('password')
        user = authenticate(username=username, password=password)
        if user:
            refresh = RefreshToken.for_user(user)
            return Response({
                'status': 'ok',
                'user_id': user.id,
                'username': user.username,
                'refresh': str(refresh),
                'access': str(refresh.access_token),
            })
        return Response({'error': 'Invalid credentials'}, status=status.HTTP_401_UNAUTHORIZED)

class ProfileViewSet(viewsets.ModelViewSet):
    queryset = Profile.objects.all()
    serializer_class = ProfileSerializer
    permission_classes = [IsAuthenticated]

    def get_queryset(self):
        user = self.request.user
        # A user can see their own profile, or a guardian can see their monitored user's profile
        if self.action == 'retrieve':
            profile_user_id = self.kwargs.get('pk')
            if Guardianship.objects.filter(guardian=user, user_id=profile_user_id).exists():
                return Profile.objects.filter(user_id=profile_user_id)
        return Profile.objects.filter(user=user)

    @action(detail=False, methods=['get', 'patch'])
    def me(self, request):
        profile, created = Profile.objects.get_or_create(user=request.user)
        if request.method == 'PATCH':
            serializer = self.get_serializer(profile, data=request.data, partial=True)
            serializer.is_valid(raise_exception=True)
            serializer.save()
            return Response(serializer.data)
        serializer = self.get_serializer(profile)
        return Response(serializer.data)

class DocumentViewSet(viewsets.ModelViewSet):
    queryset = Document.objects.all()
    serializer_class = DocumentSerializer
    permission_classes = [IsAuthenticated]

    def get_queryset(self):
        return Document.objects.filter(user=self.request.user)

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)

class SOSAlertViewSet(viewsets.ModelViewSet):
    serializer_class = SOSAlertSerializer
    permission_classes = [IsAuthenticated]

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)

    def get_queryset(self):
        user = self.request.user
        # Guardians can see alerts from users they monitor, plus their own
        monitored_user_ids = Guardianship.objects.filter(guardian=user).values_list('user_id', flat=True)
        return SOSAlert.objects.filter(models.Q(user=user) | models.Q(user_id__in=monitored_user_ids)).order_by('-timestamp')

class GuardianshipViewSet(viewsets.ModelViewSet):
    serializer_class = GuardianshipSerializer
    permission_classes = [IsAuthenticated]

    def get_queryset(self):
        return Guardianship.objects.filter(guardian=self.request.user)

    def perform_create(self, serializer):
        serializer.save(guardian=self.request.user)

    @action(detail=False, methods=['post'])
    def invite(self, request):
        email = request.data.get('email')
        relationship = request.data.get('relationship', 'Family')
        try:
            user_to_monitor = User.objects.get(email=email)
            guardianship, created = Guardianship.objects.get_or_create(
                guardian=request.user, 
                user=user_to_monitor,
                defaults={'relationship_type': relationship}
            )
            return Response({'status': 'ok', 'message': 'User linked successfully'}, status=status.HTTP_201_CREATED)
        except User.DoesNotExist:
            return Response({'error': 'User with this email not found'}, status=status.HTTP_404_NOT_FOUND)
